package br.com.oficina48.infrastructure.messaging.consumer;

import br.com.oficina48.application.usecase.ordemservico.FinalizarOrdemServicoUseCase;
import br.com.oficina48.infrastructure.messaging.event.ExecucaoFinalizadaEvent;
import io.awspring.cloud.sqs.annotation.SqsListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(
        name = "app.messaging.sqs.enabled",
        havingValue = "true",
        matchIfMissing = true
)
public class ExecucaoFinalizadaConsumer {

    private final FinalizarOrdemServicoUseCase useCase;

    public ExecucaoFinalizadaConsumer(
            FinalizarOrdemServicoUseCase useCase) {

        this.useCase = useCase;
    }

    @SqsListener("${queue.execucao-finalizada}${SUFIXO_LOCAL:}")
    public void receber(ExecucaoFinalizadaEvent evento) {

        useCase.executar(evento);
    }
}
