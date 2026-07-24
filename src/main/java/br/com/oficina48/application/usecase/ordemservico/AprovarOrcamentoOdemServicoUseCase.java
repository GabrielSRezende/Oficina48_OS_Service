package br.com.oficina48.application.usecase.ordemservico;

import br.com.oficina48.domain.enums.StatusOrdemServico;
import br.com.oficina48.domain.model.OrdemServico;
import br.com.oficina48.domain.repository.OrdemServicoRepository;
import br.com.oficina48.infrastructure.messaging.event.ExecucaoSolicitadaEvent;
import br.com.oficina48.infrastructure.messaging.event.OrcamentoAprovadoEvent;
import br.com.oficina48.infrastructure.messaging.producer.SqsProducer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.transaction.annotation.Transactional;

import br.com.oficina48.infrastructure.util.DateUtils;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZonedDateTime;

public class AprovarOrcamentoOdemServicoUseCase {

    private static final Logger log = LoggerFactory.getLogger(AprovarOrcamentoOdemServicoUseCase.class);

    private final BuscarOrdemServicoPorIdUseCase buscarOrdemServicoPorIdUseCase;
    private final OrdemServicoRepository repository;
    private final SqsProducer sqsProducer;

    public AprovarOrcamentoOdemServicoUseCase(
            OrdemServicoRepository repository,
            BuscarOrdemServicoPorIdUseCase buscarOrdemServicoPorIdUseCase,
            SqsProducer sqsProducer) {
        this.repository = repository;
        this.buscarOrdemServicoPorIdUseCase = buscarOrdemServicoPorIdUseCase;
        this.sqsProducer = sqsProducer;
    }

    @Transactional
    public void executar(OrcamentoAprovadoEvent evento) {
        OrdemServico os = buscarOrdemServicoPorIdUseCase.executar(evento.ordemServicoId());

        StatusOrdemServico statusAnterior = os.getStatus();
        LocalDateTime entradaNoStatus = os.getDataUltimaAlteracaoOuAbertura();

        os.aprovarOrcamento();
        repository.salvar(os);

        try {
            sqsProducer.enviarExecucaoSolicitada(new ExecucaoSolicitadaEvent(
                    os.getSagaId(),
                    LocalDateTime.now(DateUtils.DEFAULT_ZONE_ID),
                    os.getId()
            ));
        } catch (RuntimeException ex) {
            repository.salvar(os);
            throw ex;
        }

        long duracaoMs = Duration.between(entradaNoStatus.atZone(DateUtils.DEFAULT_ZONE_ID), ZonedDateTime.now(DateUtils.DEFAULT_ZONE_ID)).toMillis();

        MDC.put("ordemId", String.valueOf(os.getId()));
        MDC.put("sagaId", os.getSagaId());
        MDC.put("statusAnterior", statusAnterior.name());
        MDC.put("status", os.getStatus().name());
        MDC.put("duracaoMs", String.valueOf(duracaoMs));
        log.info("ordem_status_alterado");
        MDC.clear();
    }
}
