package br.com.oficina48.infrastructure.messaging.consumer;

import br.com.oficina48.application.usecase.ordemservico.FinalizarDiagnosticoOrdemServicoUseCase;
import br.com.oficina48.infrastructure.messaging.event.DiagnosticoFinalizadoEvent;
import io.awspring.cloud.sqs.annotation.SqsListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(
        name = "app.messaging.sqs.enabled",
        havingValue = "true",
        matchIfMissing = true
)
public class DiagnosticoFinalizadoConsumer {

    private final FinalizarDiagnosticoOrdemServicoUseCase useCase;

    public DiagnosticoFinalizadoConsumer(
            FinalizarDiagnosticoOrdemServicoUseCase useCase) {

        this.useCase = useCase;
    }

    @SqsListener("${queue.diagnostico-finalizado}${SUFIXO_LOCAL:}")
    public void receber(DiagnosticoFinalizadoEvent evento) {

        System.out.println("================================");
        System.out.println("MENSAGEM RECEBIDA");
        System.out.println("OS: " + evento.ordemServicoId());
        System.out.println("================================");

        useCase.executar(evento);
    }
}
