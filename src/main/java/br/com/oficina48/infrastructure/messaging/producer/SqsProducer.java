package br.com.oficina48.infrastructure.messaging.producer;

import br.com.oficina48.infrastructure.messaging.event.DiagnosticoSolicitadoEvent;
import br.com.oficina48.infrastructure.messaging.event.ExecucaoSolicitadaEvent;
import br.com.oficina48.infrastructure.messaging.event.OrcamentoSolicitadoEvent;
import io.awspring.cloud.sqs.operations.SqsTemplate;
import org.springframework.stereotype.Component;

@Component
public class SqsProducer {

    private final SqsTemplate sqsTemplate;

    public SqsProducer(SqsTemplate sqsTemplate) {
        this.sqsTemplate = sqsTemplate;
    }

    public void enviarDiagnosticoSolicitado(
            DiagnosticoSolicitadoEvent evento) {

        sqsTemplate.send(
                "diagnostico-solicitado",
                evento
        );
    }

    public void enviarOrcamentoSolicitado(
            OrcamentoSolicitadoEvent evento) {

        sqsTemplate.send(
                "orcamento-solicitado",
                evento
        );
    }

    public void enviarExecucaoSolicitada(
            ExecucaoSolicitadaEvent evento) {

        sqsTemplate.send(
                "execucao-solicitada",
                evento
        );
    }
}