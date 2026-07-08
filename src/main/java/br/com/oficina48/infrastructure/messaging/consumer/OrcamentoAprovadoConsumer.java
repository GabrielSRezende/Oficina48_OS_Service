package br.com.oficina48.infrastructure.messaging.consumer;

import br.com.oficina48.application.usecase.ordemservico.AprovarOrcamentoOdemServicoUseCase;
import br.com.oficina48.infrastructure.messaging.event.OrcamentoAprovadoEvent;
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
public class OrcamentoAprovadoConsumer {

    private final AprovarOrcamentoOdemServicoUseCase useCase;

    public OrcamentoAprovadoConsumer(
            AprovarOrcamentoOdemServicoUseCase useCase) {

        this.useCase = useCase;
    }

    @SqsListener("${queue.orcamento-aprovado:orcamento-aprovado}")
    public void receber(OrcamentoAprovadoEvent evento) {
        log.info("\nMensagem recebida em: orcamento-aprovado. Mensagem: \n{}", evento);
        useCase.executar(evento);
    }
}
