package br.com.oficina48.infrastructure.messaging.consumer;

import br.com.oficina48.application.usecase.ordemservico.RecusarOrcamentoOrdemServicoUseCase;
import br.com.oficina48.infrastructure.messaging.event.OrcamentoReprovadoEvent;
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
public class OrcamentoReprovadoConsumer {

    private final RecusarOrcamentoOrdemServicoUseCase useCase;

    public OrcamentoReprovadoConsumer(
            RecusarOrcamentoOrdemServicoUseCase useCase) {

        this.useCase = useCase;
    }

    @SqsListener("${queue.orcamento-reprovado:orcamento-reprovado}")
    public void receber(OrcamentoReprovadoEvent evento) {
        log.info("\nMensagem recebida em: orcamento-reprovado. Mensagem: \n{}", evento);
        this.useCase.executar(evento);
    }
}
