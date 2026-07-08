package br.com.oficina48.infrastructure.messaging.consumer;

import br.com.oficina48.application.usecase.ordemservico.EntregarOrdemServicoUseCase;
import br.com.oficina48.infrastructure.messaging.event.FaturamentoConcluidoEvent;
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
public class FaturamentoFinalizadoConsumer {

    private final EntregarOrdemServicoUseCase useCase;

    public FaturamentoFinalizadoConsumer(
            EntregarOrdemServicoUseCase useCase) {

        this.useCase = useCase;
    }

    @SqsListener("${queue.faturamento-concluido:faturamento-concluido}")
    public void receber(FaturamentoConcluidoEvent evento) {
        log.info("\nMensagem recebida em: faturamento-concluido. Mensagem: \n{}", evento);
        useCase.executar(evento);
    }
}
