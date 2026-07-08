package br.com.oficina48.application.usecase.ordemservico;

import br.com.oficina48.domain.enums.StatusOrdemServico;
import br.com.oficina48.domain.model.OrdemServico;
import br.com.oficina48.domain.repository.OrdemServicoRepository;
import br.com.oficina48.infrastructure.messaging.event.ExecucaoFinalizadaEvent;
import br.com.oficina48.infrastructure.messaging.event.FaturamentoSolicitadoEvent;
import br.com.oficina48.infrastructure.messaging.producer.SqsProducer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.UUID;

public class FinalizarOrdemServicoUseCase {

    private static final Logger log = LoggerFactory.getLogger(FinalizarOrdemServicoUseCase.class);

    private final BuscarOrdemServicoPorIdUseCase buscarOrdemServicoPorIdUseCase;
    private final OrdemServicoRepository repository;
    private final SqsProducer sqsProducer;

    public FinalizarOrdemServicoUseCase(
            OrdemServicoRepository repository,
            BuscarOrdemServicoPorIdUseCase buscarOrdemServicoPorIdUseCase,
            SqsProducer sqsProducer) {
        this.repository = repository;
        this.buscarOrdemServicoPorIdUseCase = buscarOrdemServicoPorIdUseCase;
        this.sqsProducer = sqsProducer;
    }

    @Transactional
    public void executar(Long id) {
        finalizar(buscarOrdemServicoPorIdUseCase.executar(id), null);
    }

    @Transactional
    public void executar(ExecucaoFinalizadaEvent evento) {
        OrdemServico os = buscarOrdemServicoPorIdUseCase.executar(evento.ordemServicoId());
        finalizar(os, evento.eventId());
    }

    private void finalizar(OrdemServico os, String eventId) {
        StatusOrdemServico statusAnterior = os.getStatus();

        LocalDateTime entradaNoStatus = os.getDataUltimaAlteracao() != null
                ? os.getDataUltimaAlteracao()
                : os.getDataAbertura();

        os.finalizar();
        repository.salvar(os);

        sqsProducer.enviarFaturamentoSolicitado(new FaturamentoSolicitadoEvent(
                os.getSagaId(),
                UUID.randomUUID().toString(),
                LocalDateTime.now(),
                os.getId(),
                os.getVeiculo().getId(),
                os.getVeiculo().getPlaca(),
                os.getValorOrcamento()
        ));

        long duracaoMs = Duration.between(entradaNoStatus, LocalDateTime.now()).toMillis();

        MDC.put("ordemId", String.valueOf(os.getId()));
        MDC.put("sagaId", os.getSagaId());
        MDC.put("statusAnterior", statusAnterior.name());
        MDC.put("status", os.getStatus().name());
        MDC.put("duracaoMs", String.valueOf(duracaoMs));
        log.info("ordem_status_alterado");
        MDC.clear();
    }

    private FaturamentoSolicitadoEvent montarEvento(OrdemServico os) {
        return new FaturamentoSolicitadoEvent(
                os.getId(),
                os.calcularOrcamento(),
                os.getVeiculo().getCliente().getUsuario().getEmail(),
                os.getVeiculo().getCliente().getNome(),
                os.getVeiculo().getCliente().getDocumento(),
                os.getObservacoes()
        );
    }
}
