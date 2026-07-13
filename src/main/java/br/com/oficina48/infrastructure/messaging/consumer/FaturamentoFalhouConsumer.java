package br.com.oficina48.infrastructure.messaging.consumer;

import io.awspring.cloud.sqs.annotation.SqsListener;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.messaging.Message;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@ConditionalOnProperty(
        name = "app.messaging.sqs.enabled",
        havingValue = "true",
        matchIfMissing = true
)
public class FaturamentoFalhouConsumer {

    @SqsListener("${queue.faturamento-falhou:faturamento-falhou}${SUFIXO_LOCAL:}")
    public void receber(Message<String> message) {
        log.info("\nMensagem recebida em: faturamento-falhou. Mensagem: \n{}", message);
    }
}
