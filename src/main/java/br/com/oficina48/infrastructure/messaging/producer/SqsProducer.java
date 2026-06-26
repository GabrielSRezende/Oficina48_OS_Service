package br.com.oficina48.infrastructure.messaging.producer;

import br.com.oficina48.infrastructure.messaging.event.DiagnosticoSolicitadoEvent;
import br.com.oficina48.infrastructure.messaging.event.ExecucaoSolicitadaEvent;
import br.com.oficina48.infrastructure.messaging.event.FaturamentoSolicitadoEvent;
import br.com.oficina48.infrastructure.messaging.event.OrcamentoSolicitadoEvent;
import io.awspring.cloud.sqs.operations.SqsTemplate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SqsProducer {

    private static final Logger log =
            LoggerFactory.getLogger(SqsProducer.class);

    private final SqsTemplate sqsTemplate;
    private final boolean enabled;

    public SqsProducer(SqsTemplate sqsTemplate) {
        this.sqsTemplate = sqsTemplate;
        this.enabled = true;
    }

    private SqsProducer() {
        this.sqsTemplate = null;
        this.enabled = false;
    }

    public static SqsProducer disabled() {
        return new SqsProducer();
    }

    public void enviarDiagnosticoSolicitado(
            DiagnosticoSolicitadoEvent evento) {

        if (!enabled) {
            log.debug("SQS desabilitado; evento diagnostico-solicitado nao sera enviado.");
            return;
        }

        assert sqsTemplate != null;
        sqsTemplate.send(
                "diagnostico-solicitado",
                evento
        );
    }

    public void enviarOrcamentoSolicitado(
            OrcamentoSolicitadoEvent evento) {

        if (!enabled) {
            log.debug("SQS desabilitado; evento orcamento-solicitado nao sera enviado.");
            return;
        }

        assert sqsTemplate != null;
        sqsTemplate.send(
                "orcamento-solicitado",
                evento
        );
    }

    public void enviarExecucaoSolicitada(
            ExecucaoSolicitadaEvent evento) {

        if (!enabled) {
            log.debug("SQS desabilitado; evento execucao-solicitada nao sera enviado.");
            return;
        }

        assert sqsTemplate != null;
        sqsTemplate.send(
                "execucao-solicitada",
                evento
        );
    }

    public void enviarFaturamentoSolicitado(
            FaturamentoSolicitadoEvent evento) {

        if (!enabled) {
            log.debug("SQS desabilitado; evento faturamento-solicitado nao sera enviado.");
            return;
        }

        assert sqsTemplate != null;
        sqsTemplate.send(
                "faturamento-solicitado",
                evento
        );
    }
}
