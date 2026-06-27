package br.com.oficina48.application.usecase.ordemservico;

import br.com.oficina48.domain.enums.StatusOrdemServico;
import br.com.oficina48.domain.model.OrdemServico;
import br.com.oficina48.domain.repository.OrdemServicoRepository;
import br.com.oficina48.infrastructure.messaging.event.DiagnosticoSolicitadoEvent;
import br.com.oficina48.infrastructure.messaging.event.InsumoEvent;
import br.com.oficina48.infrastructure.messaging.event.PecaEvent;
import br.com.oficina48.infrastructure.messaging.event.ServicoEvent;
import br.com.oficina48.infrastructure.messaging.producer.SqsProducer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.UUID;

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

    public void executar(Long id) {
        OrdemServico os = buscarOrdemServicoPorIdUseCase.executar(id);
        StatusOrdemServico statusAnterior = os.getStatus();
        String sagaId = UUID.randomUUID().toString();

        LocalDateTime entradaNoStatus = os.getDataUltimaAlteracao() != null
                ? os.getDataUltimaAlteracao()
                : os.getDataAbertura();

        os.iniciarDiagnostico();
        os.iniciarSagaDiagnostico(sagaId);
        repository.salvar(os);

        try {
            sqsProducer.enviarDiagnosticoSolicitado(montarEvento(os));
        } catch (RuntimeException ex) {
            os.marcarSagaComFalha("Falha ao publicar diagnostico-solicitado");
            repository.salvar(os);
            throw ex;
        }

        long duracaoMs = Duration.between(entradaNoStatus, LocalDateTime.now()).toMillis();

        MDC.put("ordemId", String.valueOf(os.getId()));
        MDC.put("sagaId", os.getSagaId());
        MDC.put("statusAnterior", statusAnterior.name());
        MDC.put("status", os.getStatus().name());
        MDC.put("sagaStatus", os.getSagaStatus().name());
        MDC.put("duracaoMs", String.valueOf(duracaoMs));
        log.info("ordem_status_alterado");
        MDC.clear();
    }

    private DiagnosticoSolicitadoEvent montarEvento(OrdemServico os) {
        return new DiagnosticoSolicitadoEvent(
                os.getSagaId(),
                UUID.randomUUID().toString(),
                LocalDateTime.now(),
                os.getId()
//                os.getVeiculo().getId(),
//                os.getVeiculo().getPlaca(),
//                os.getVeiculo().getModelo(),
//                os.getItensServico().stream()
//                        .map(item -> new ServicoEvent(
//                                item.getServico().getId(),
//                                item.getServico().getDescricao(),
//                                item.getQuantidade()
//                        ))
//                        .toList(),
//                os.getItensPeca().stream()
//                        .map(item -> new PecaEvent(
//                                item.getPeca().getId(),
//                                item.getPeca().getNome(),
//                                item.getQuantidade()
//                        ))
//                        .toList(),
//                os.getItensInsumo().stream()
//                        .map(item -> new InsumoEvent(
//                                item.getInsumo().getId(),
//                                item.getInsumo().getNome(),
//                                item.getQuantidade()
//                        ))
//                        .toList()
        );
    }
}
