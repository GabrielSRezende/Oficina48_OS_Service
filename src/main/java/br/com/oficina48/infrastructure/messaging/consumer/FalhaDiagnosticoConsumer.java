package br.com.oficina48.infrastructure.messaging.consumer;

import br.com.oficina48.application.usecase.ordemservico.TratarFalhaExecutionUseCase;
import br.com.oficina48.infrastructure.messaging.event.FalhaConsumerEvent;
import io.awspring.cloud.sqs.annotation.SqsListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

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

    @SqsListener("${queue.falha-execution-service}${SUFIXO_LOCAL:}")
    public void receber(FalhaConsumerEvent evento) {

        System.out.println("================================");
        System.out.printf("MENSAGEM RECEBIDA NA CLASSE: [%s]".formatted(this.getClass().getCanonicalName()));
        System.out.printf("MENSAGEM: [%s]".formatted(evento));
        System.out.println("OS: " + evento.ordemServicoId());
        System.out.println("================================");

        useCase.executar(evento);
    }
}
