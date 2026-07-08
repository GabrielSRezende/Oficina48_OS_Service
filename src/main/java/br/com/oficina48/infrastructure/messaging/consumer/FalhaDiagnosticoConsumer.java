package br.com.oficina48.infrastructure.messaging.consumer;

import br.com.oficina48.application.usecase.ordemservico.TratarFalhaExecutionUseCase;
import br.com.oficina48.infrastructure.messaging.event.FalhaConsumerEvent;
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
public class FalhaDiagnosticoConsumer {

    private final TratarFalhaExecutionUseCase useCase;

    public FalhaDiagnosticoConsumer(
            TratarFalhaExecutionUseCase useCase) {

        this.useCase = useCase;
    }

    @SqsListener("${queue.falha-execution-service:falha-execution-service}")
    public void receber(FalhaConsumerEvent evento) {
        log.info("\nMensagem recebida em: falha-execution-service. Mensagem: \n{}", evento);
        useCase.executar(evento);
    }
}
