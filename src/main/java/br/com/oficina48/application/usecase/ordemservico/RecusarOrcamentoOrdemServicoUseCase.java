package br.com.oficina48.application.usecase.ordemservico;

import br.com.oficina48.domain.enums.StatusOrdemServico;
import br.com.oficina48.domain.model.OrdemServico;
import br.com.oficina48.domain.repository.OrdemServicoRepository;
import br.com.oficina48.infrastructure.messaging.event.DiagnosticoSolicitadoEvent;
import br.com.oficina48.infrastructure.messaging.event.OrcamentoReprovadoEvent;
import br.com.oficina48.infrastructure.messaging.producer.SqsProducer;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.*;
import org.springframework.transaction.annotation.Transactional;

import br.com.oficina48.infrastructure.util.DateUtils;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZonedDateTime;

@Slf4j
public class RecusarOrcamentoOrdemServicoUseCase {

    private final BuscarOrdemServicoPorIdUseCase buscarOrdemServicoPorIdUseCase;
    private final CriarOrdemServicoUseCase criarOrdemServicoUseCase;
    private final OrdemServicoRepository repository;
    private final SqsProducer sqsProducer;

    public RecusarOrcamentoOrdemServicoUseCase(
            OrdemServicoRepository repository,
            BuscarOrdemServicoPorIdUseCase buscarOrdemServicoPorIdUseCase,
            CriarOrdemServicoUseCase criarOrdemServicoUseCase,
            SqsProducer sqsProducer
    ) {
        this.repository = repository;
        this.buscarOrdemServicoPorIdUseCase = buscarOrdemServicoPorIdUseCase;
        this.criarOrdemServicoUseCase = criarOrdemServicoUseCase;
        this.sqsProducer = sqsProducer;
    }

    @Transactional
    public void executar(OrcamentoReprovadoEvent evento) {
        OrdemServico os = buscarOrdemServicoPorIdUseCase.executar(evento.ordemServicoId());
        recusar(os, evento);
    }

    private void recusar(OrdemServico ordemServico, OrcamentoReprovadoEvent evento) {
        StatusOrdemServico statusAnterior = ordemServico.getStatus();

        LocalDateTime entradaNoStatus = ordemServico.getDataUltimaAlteracaoOuAbertura();

        ordemServico.recusarOrcamento();

        ordemServico.setMotivoErro(evento.motivoErro());

        this.sqsProducer.enviarOrcamentoRecusadoParaExecution(new OrcamentoReprovadoEvent(ordemServico.getId(), ordemServico.getSagaId(), null));

        this.repository.salvar(ordemServico);

        this.criaNovaOrdemServicoEEnviaDiagnosticoSolicitado(ordemServico);

        long duracaoMs = Duration.between(entradaNoStatus.atZone(DateUtils.DEFAULT_ZONE_ID), ZonedDateTime.now(DateUtils.DEFAULT_ZONE_ID)).toMillis();

        MDC.put("ordemId", String.valueOf(ordemServico.getId()));
        MDC.put("sagaId", ordemServico.getSagaId());
        MDC.put("statusAnterior", statusAnterior.name());
        MDC.put("status", ordemServico.getStatus().name());
        MDC.put("duracaoMs", String.valueOf(duracaoMs));
        log.info("ordem_status_alterado");
        MDC.clear();
    }

    private void criaNovaOrdemServicoEEnviaDiagnosticoSolicitado(OrdemServico ordemServicoCancelada) {
        final var novaOrdemServico = this.criarOrdemServicoUseCase.executar(ordemServicoCancelada);

        this.sqsProducer.enviarDiagnosticoSolicitado(new DiagnosticoSolicitadoEvent(
                novaOrdemServico.getSagaId(),
                LocalDateTime.now(DateUtils.DEFAULT_ZONE_ID),
                novaOrdemServico.getId(),
                novaOrdemServico.getVeiculo().getId(),
                novaOrdemServico.getVeiculo().getPlaca(),
                novaOrdemServico.getVeiculo().getModelo()
        ));
    }
}
