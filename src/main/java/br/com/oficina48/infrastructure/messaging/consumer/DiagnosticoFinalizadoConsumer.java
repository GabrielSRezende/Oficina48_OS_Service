package br.com.oficina48.infrastructure.messaging.consumer;

import br.com.oficina48.application.usecase.ordemservico.FinalizarDiagnosticoOrdemServicoUseCase;
import br.com.oficina48.infrastructure.messaging.event.DiagnosticoFinalizadoEvent;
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
public class DiagnosticoFinalizadoConsumer {

    private final FinalizarDiagnosticoOrdemServicoUseCase useCase;

    public DiagnosticoFinalizadoConsumer(
            FinalizarDiagnosticoOrdemServicoUseCase useCase) {

        this.useCase = useCase;
    }

    @SqsListener("${queue.diagnostico-finalizado:diagnostico-finalizado}")
    public void receber(DiagnosticoFinalizadoEvent evento) {
        log.info("\nMensagem recebida em: diagnostico-finalizado. Mensagem: \n{}", evento);
        useCase.executar(evento);
    }
}
