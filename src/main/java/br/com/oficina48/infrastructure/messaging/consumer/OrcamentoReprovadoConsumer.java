package br.com.oficina48.infrastructure.messaging.consumer;

import br.com.oficina48.application.usecase.ordemservico.RecusarOrcamentoOrdemServicoUseCase;
import br.com.oficina48.infrastructure.messaging.event.OrcamentoReprovadoEvent;
import io.awspring.cloud.sqs.annotation.SqsListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(
        name = "app.messaging.sqs.enabled",
        havingValue = "true",
        matchIfMissing = true
)
public class OrcamentoReprovadoConsumer {

    private final RecusarOrcamentoOrdemServicoUseCase useCase;

    public OrcamentoReprovadoConsumer(
            RecusarOrcamentoOrdemServicoUseCase useCase) {

        this.useCase = useCase;
    }

    @SqsListener("${queue.orcamento-reprovado}${SUFIXO_LOCAL:}")
    public void receber(
            OrcamentoReprovadoEvent evento) {

        useCase.executar(evento);
    }
}
