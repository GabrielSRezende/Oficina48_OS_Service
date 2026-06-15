package br.com.oficina48.infrastructure.messaging.consumer;

import br.com.oficina48.application.usecase.ordemservico.AprovarOrcamentoOdemServicoUseCase;
import br.com.oficina48.infrastructure.messaging.event.OrcamentoAprovadoEvent;
import io.awspring.cloud.sqs.annotation.SqsListener;
import org.springframework.stereotype.Component;

@Component
public class OrcamentoAprovadoConsumer {

    private final AprovarOrcamentoOdemServicoUseCase useCase;

    public OrcamentoAprovadoConsumer(
            AprovarOrcamentoOdemServicoUseCase useCase) {

        this.useCase = useCase;
    }

    @SqsListener("orcamento-aprovado")
    public void receber(
            OrcamentoAprovadoEvent evento) {

        useCase.executar(
                evento.ordemServicoId()
        );
    }
}