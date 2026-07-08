package br.com.oficina48.infrastructure.messaging.consumer;

import br.com.oficina48.application.usecase.ordemservico.EntregarOrdemServicoUseCase;
import br.com.oficina48.infrastructure.messaging.event.FaturamentoConcluidoEvent;
import br.com.oficina48.infrastructure.messaging.event.OrcamentoAprovadoEvent;
import io.awspring.cloud.sqs.annotation.SqsListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(
        name = "app.messaging.sqs.enabled",
        havingValue = "true",
        matchIfMissing = true
)
public class FaturamentoFinalizadoConsumer {

    private final EntregarOrdemServicoUseCase useCase;

    public FaturamentoFinalizadoConsumer(
            EntregarOrdemServicoUseCase useCase) {

        this.useCase = useCase;
    }

    @SqsListener("${queue.faturamento-concluido}${SUFIXO_LOCAL:}")
    public void receber(
            FaturamentoConcluidoEvent evento) {

        useCase.executar(evento);
    }
}
