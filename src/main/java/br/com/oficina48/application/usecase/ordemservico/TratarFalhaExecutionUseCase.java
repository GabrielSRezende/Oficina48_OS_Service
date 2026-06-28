package br.com.oficina48.application.usecase.ordemservico;

import br.com.oficina48.domain.enums.*;
import br.com.oficina48.domain.model.OrdemServico;
import br.com.oficina48.domain.repository.OrdemServicoRepository;
import br.com.oficina48.infrastructure.exception.BusinessException;
import br.com.oficina48.infrastructure.messaging.event.*;
import br.com.oficina48.infrastructure.messaging.producer.SqsProducer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

public class TratarFalhaExecutionUseCase {

    private static final Logger log = LoggerFactory.getLogger(TratarFalhaExecutionUseCase.class);

    private final OrdemServicoRepository repository;
    private final BuscarOrdemServicoPorIdUseCase buscarOrdemServicoPorIdUseCase;
    private final SqsProducer sqsProducer;

    public TratarFalhaExecutionUseCase(
            OrdemServicoRepository repository,
            BuscarOrdemServicoPorIdUseCase buscarOrdemServicoPorIdUseCase,
            SqsProducer sqsProducer) {
        this.repository = repository;
        this.buscarOrdemServicoPorIdUseCase = buscarOrdemServicoPorIdUseCase;
        this.sqsProducer = sqsProducer;
    }

    @Transactional
    public void executar(FalhaConsumerEvent evento) {
        var os = buscarOrdemServicoPorIdUseCase.executar(evento.ordemServicoId());

        if (!os.getSagaId().equals(evento.sagaId())) {
            return;
        }

        final var motivoErro = MotivoErroExecution.valueOf(evento.motivoErro());

        switch (motivoErro) {
            case ORDEM_SERVICO_NAO_ENCONTRADA:
            case EQUIPAMENTO_DIAGNOSTICO_OFFLINE:
                os.setStatus(StatusOrdemServico.RECEBIDA);
                break;

            case DIAGNOSTICO_REJEITADO_PELO_CLIENTE:
                os.setStatus(StatusOrdemServico.CANCELADA);
                break;

            case INSUMOS_INSUFICIENTES:
                os.setStatus(StatusOrdemServico.CANCELADA);
                break;
        }

        os.setMotivoErro(motivoErro.name());

        repository.salvar(os);
    }
}
