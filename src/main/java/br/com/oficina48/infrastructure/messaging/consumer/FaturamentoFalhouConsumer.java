package br.com.oficina48.infrastructure.messaging.consumer;

import br.com.oficina48.application.usecase.ordemservico.ReverterFinalizacaoPorFalhaFaturamentoUseCase;
import br.com.oficina48.infrastructure.messaging.event.FaturamentoFalhouEvent;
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
public class FaturamentoFalhouConsumer {

    private final ReverterFinalizacaoPorFalhaFaturamentoUseCase useCase;

    public FaturamentoFalhouConsumer(ReverterFinalizacaoPorFalhaFaturamentoUseCase useCase) {
        this.useCase = useCase;
    }

    @SqsListener("${queue.faturamento-falhou:faturamento-falhou}")
    public void receber(FaturamentoFalhouEvent evento) {
        log.info("\nMensagem recebida em: faturamento-falhou. Mensagem: \n{}", evento);
        useCase.executar(evento);
    }
}
