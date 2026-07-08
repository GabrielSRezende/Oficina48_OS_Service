package br.com.oficina48.infrastructure.messaging.consumer;

import br.com.oficina48.application.usecase.ordemservico.AprovarOrcamentoOdemServicoUseCase;
import br.com.oficina48.infrastructure.messaging.event.OrcamentoAprovadoEvent;
import io.awspring.cloud.sqs.annotation.SqsListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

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

    @SqsListener("${queue.orcamento-aprovado}${SUFIXO_LOCAL:}")
    public void receber(
            OrcamentoAprovadoEvent evento) {

        System.out.println("================================");
        System.out.println("MENSAGEM RECEBIDA APROVAÇÃO");
        System.out.println("OS: " + evento.ordemServicoId());
        System.out.println("================================");

        useCase.executar(evento);
    }
}
