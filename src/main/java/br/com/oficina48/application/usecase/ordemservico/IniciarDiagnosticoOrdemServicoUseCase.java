package br.com.oficina48.application.usecase.ordemservico;

import br.com.oficina48.domain.enums.StatusOrdemServico;
import br.com.oficina48.domain.model.OrdemServico;
import br.com.oficina48.domain.repository.OrdemServicoRepository;
import br.com.oficina48.infrastructure.messaging.event.DiagnosticoSolicitadoEvent;
import br.com.oficina48.infrastructure.messaging.producer.SqsProducer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.transaction.annotation.Transactional;

import br.com.oficina48.infrastructure.util.DateUtils;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZonedDateTime;

public class IniciarDiagnosticoOrdemServicoUseCase {

    private static final Logger log = LoggerFactory.getLogger(IniciarDiagnosticoOrdemServicoUseCase.class);

    private final BuscarOrdemServicoPorIdUseCase buscarOrdemServicoPorIdUseCase;
    private final OrdemServicoRepository repository;
    private final SqsProducer sqsProducer;

    public IniciarDiagnosticoOrdemServicoUseCase(
            OrdemServicoRepository repository,
            BuscarOrdemServicoPorIdUseCase buscarOrdemServicoPorIdUseCase,
            SqsProducer sqsProducer) {
        this.repository = repository;
        this.buscarOrdemServicoPorIdUseCase = buscarOrdemServicoPorIdUseCase;
        this.sqsProducer = sqsProducer;
    }

    @Transactional
    public void executar(Long id) {
        OrdemServico os = buscarOrdemServicoPorIdUseCase.executar(id);
        StatusOrdemServico statusAnterior = os.getStatus();

        LocalDateTime entradaNoStatus = os.getDataUltimaAlteracaoOuAbertura();

        os.iniciarDiagnostico();
        repository.salvar(os);

        try {
            sqsProducer.enviarDiagnosticoSolicitado(new DiagnosticoSolicitadoEvent(
                    os.getSagaId(),
                    LocalDateTime.now(DateUtils.DEFAULT_ZONE_ID),
                    os.getId(),
                    os.getVeiculo().getId(),
                    os.getVeiculo().getPlaca(),
                    os.getVeiculo().getModelo()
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
