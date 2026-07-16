package br.com.oficina48.infrastructure.messaging.producer;

import br.com.oficina48.infrastructure.config.QueueProperties;
import br.com.oficina48.infrastructure.messaging.EventMapper;
import br.com.oficina48.infrastructure.messaging.event.*;
import io.awspring.cloud.sqs.operations.SqsTemplate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SqsProducer {

    private static final Logger log = LoggerFactory.getLogger(SqsProducer.class);

    private final SqsTemplate sqsTemplate;
    private final QueueProperties queueProperties;
    private final EventMapper eventMapper;
    private final boolean enabled;

    public SqsProducer(SqsTemplate sqsTemplate, QueueProperties queueProperties, EventMapper eventMapper) {
        this.sqsTemplate = sqsTemplate;
        this.queueProperties = queueProperties;
        this.eventMapper = eventMapper;
        this.enabled = true;
    }

    private SqsProducer() {
        this.sqsTemplate = null;
        this.queueProperties = null;
        this.eventMapper = null;
        this.enabled = false;
    }

    public static SqsProducer disabled() {
        return new SqsProducer();
    }

    public void enviarDiagnosticoSolicitado(DiagnosticoSolicitadoEvent evento) {
        if (!this.isSqsEnabled("diagnostico-solicitado")) return;
        String json = this.eventMapper.toJson(evento);
        this.send(queueProperties.diagnosticoSolicitado(), json);
    }

    public void enviarOrcamentoSolicitado(OrcamentoSolicitadoEvent evento) {
        if (!this.isSqsEnabled("orcamento-solicitado")) return;
        String json = this.eventMapper.toJson(evento);
        this.send(queueProperties.orcamentoSolicitado(), json);
    }

    public void enviarExecucaoSolicitada(ExecucaoSolicitadaEvent evento) {
        if (!this.isSqsEnabled("execucao-solicitada")) return;
        String json = this.eventMapper.toJson(evento);
        this.send(queueProperties.execucaoSolicitada(), json);
    }

    public void enviarFaturamentoSolicitado(FaturamentoSolicitadoEvent evento) {
        if (!this.isSqsEnabled("faturamento-solicitado")) return;
        String json = this.eventMapper.toJson(evento);
        this.send(queueProperties.faturamentoSolicitado(), json);
    }

    public void enviarOrcamentoRecusadoParaExecution(OrcamentoReprovadoEvent evento) {
        if (!this.isSqsEnabled("orcamento-recusado")) return;
        String json = this.eventMapper.toJson(evento);
        this.send(queueProperties.orcamentoReprovadoExecution(), json);
    }

    private void send(String queue, String payload) {
        this.sqsTemplate.send(to -> to
                .queue(queue)
                .payload(payload));
    }

    private boolean isSqsEnabled(String queue) {
        if (!enabled) {
            log.debug("SQS desabilitado; evento {} nao sera enviado.", queue);
            return false;
        }
        return true;
    }
}
