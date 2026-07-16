package br.com.oficina48.infrastructure.messaging.consumer;

import br.com.oficina48.application.usecase.ordemservico.ReverterFinalizacaoPorFalhaFaturamentoUseCase;
import br.com.oficina48.infrastructure.messaging.event.FalhaPagamentoEvent;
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
public class FalhaPagamentoConsumer {

    private final ReverterFinalizacaoPorFalhaFaturamentoUseCase useCase;

    public FalhaPagamentoConsumer(ReverterFinalizacaoPorFalhaFaturamentoUseCase useCase) {
        this.useCase = useCase;
    }

    @SqsListener("${queue.falha-pagamento:falha-pagamento}")
    public void receber(FalhaPagamentoEvent evento) {
        log.info("\nMensagem recebida em: falha-pagamento. Mensagem: \n{}", evento);
        useCase.executar(evento);
    }
}
