package br.com.oficina48.application.usecase.ordemservico;

import br.com.oficina48.domain.enums.StatusSagaOrdemServico;
import br.com.oficina48.domain.model.OrdemServico;
import br.com.oficina48.domain.repository.OrdemServicoRepository;
import br.com.oficina48.infrastructure.messaging.event.DiagnosticoFinalizadoEvent;
import br.com.oficina48.infrastructure.messaging.event.OrcamentoSolicitadoEvent;
import br.com.oficina48.infrastructure.messaging.producer.SqsProducer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

public class FinalizarDiagnosticoOrdemServicoUseCase {

    private static final Logger log = LoggerFactory.getLogger(FinalizarDiagnosticoOrdemServicoUseCase.class);

    private final OrdemServicoRepository repository;
    private final BuscarOrdemServicoPorIdUseCase buscarOrdemServicoPorIdUseCase;
    private final SqsProducer sqsProducer;

    public FinalizarDiagnosticoOrdemServicoUseCase(
            OrdemServicoRepository repository,
            BuscarOrdemServicoPorIdUseCase buscarOrdemServicoPorIdUseCase,
            SqsProducer sqsProducer) {
        this.repository = repository;
        this.buscarOrdemServicoPorIdUseCase = buscarOrdemServicoPorIdUseCase;
        this.sqsProducer = sqsProducer;
    }

    @Transactional
    public void executar(DiagnosticoFinalizadoEvent evento) {
        OrdemServico os = buscarOrdemServicoPorIdUseCase.executar(evento.ordemServicoId());

        os.aguardarAprovacao();
        repository.salvar(os);

        try {
            sqsProducer.enviarOrcamentoSolicitado(new OrcamentoSolicitadoEvent(
                    os.getSagaId(),
                    LocalDateTime.now(),
                    os.getId(),
                    os.getVeiculo().getId(),
                    os.getVeiculo().getPlaca()
            ));
        } catch (RuntimeException ex) {
            repository.salvar(os);
            throw ex;
        }
    }
}
