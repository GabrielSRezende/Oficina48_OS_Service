package br.com.oficina48.infrastructure.messaging.consumer;

import br.com.oficina48.application.usecase.ordemservico.FinalizarOrdemServicoUseCase;
import br.com.oficina48.infrastructure.messaging.event.ExecucaoFinalizadaEvent;
import io.awspring.cloud.sqs.annotation.SqsListener;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Slf4j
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

    @SqsListener("${queue.execucao-finalizada:execucao-finalizada}${SUFIXO_LOCAL:}")
    public void receber(ExecucaoFinalizadaEvent evento) {
        log.info("\nMensagem recebida em: execucao-finalizada. Mensagem: \n{}", evento);
        useCase.executar(evento);
    }
}
