package br.com.oficina48.infrastructure.messaging.producer;

import br.com.oficina48.infrastructure.config.QueueProperties;
import br.com.oficina48.infrastructure.messaging.event.DiagnosticoSolicitadoEvent;
import br.com.oficina48.infrastructure.messaging.event.ExecucaoSolicitadaEvent;
import br.com.oficina48.infrastructure.messaging.event.FaturamentoSolicitadoEvent;
import br.com.oficina48.infrastructure.messaging.event.OrcamentoSolicitadoEvent;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.awspring.cloud.sqs.operations.SqsTemplate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SqsProducer {

    private static final Logger log = LoggerFactory.getLogger(SqsProducer.class);

    private final SqsTemplate sqsTemplate;
    private final ObjectMapper objectMapper;
    private final QueueProperties queueProperties;
    private final boolean enabled;

    public SqsProducer(SqsTemplate sqsTemplate, ObjectMapper objectMapper, QueueProperties queueProperties) {
        this.sqsTemplate = sqsTemplate;
        this.objectMapper = objectMapper;
        this.queueProperties = queueProperties;
        this.enabled = true;
    }

    private SqsProducer() {
        this.sqsTemplate = null;
        this.objectMapper = null;
        this.queueProperties = null;
        this.enabled = false;
    }

    public static SqsProducer disabled() {
        return new SqsProducer();
    }

    public void enviarDiagnosticoSolicitado(DiagnosticoSolicitadoEvent evento) {
        if (!enabled) {
            log.debug("SQS desabilitado; evento diagnostico-solicitado nao sera enviado.");
            return;
        }

        try {
            String json = objectMapper.writeValueAsString(evento);
            sqsTemplate.send(to -> to
                    .queue(queueProperties.diagnosticoSolicitado())
                    .payload(json)
            );
        } catch (JsonProcessingException e) {
            log.error("Erro ao serializar DiagnosticoSolicitadoEvent", e);
            throw new RuntimeException(e);
        }
    }

    public void enviarOrcamentoSolicitado(OrcamentoSolicitadoEvent evento) {
        if (!enabled) {
            log.debug("SQS desabilitado; evento orcamento-solicitado nao sera enviado.");
            return;
        }

        try {
            String json = objectMapper.writeValueAsString(evento);
            sqsTemplate.send(to -> to
                    .queue(queueProperties.orcamentoSolicitado())
                    .payload(json)
            );
        } catch (JsonProcessingException e) {
            log.error("Erro ao serializar OrcamentoSolicitadoEvent", e);
            throw new RuntimeException(e);
        }
    }

    public void enviarExecucaoSolicitada(ExecucaoSolicitadaEvent evento) {
        if (!enabled) {
            log.debug("SQS desabilitado; evento execucao-solicitada nao sera enviado.");
            return;
        }

        try {
            String json = objectMapper.writeValueAsString(evento);
            sqsTemplate.send(to -> to
                    .queue(queueProperties.execucaoSolicitada())
                    .payload(json)
            );
        } catch (JsonProcessingException e) {
            log.error("Erro ao serializar ExecucaoSolicitadaEvent", e);
            throw new RuntimeException(e);
        }
    }

    public void enviarFaturamentoSolicitado(FaturamentoSolicitadoEvent evento) {
        if (!enabled) {
            log.debug("SQS desabilitado; evento faturamento-solicitado nao sera enviado.");
            return;
        }

        try {
            String json = objectMapper.writeValueAsString(evento);
            sqsTemplate.send(to -> to
                    .queue(queueProperties.faturamentoSolicitado())
                    .payload(json)
            );
        } catch (JsonProcessingException e) {
            log.error("Erro ao serializar FaturamentoSolicitadoEvent", e);
            throw new RuntimeException(e);
        }
    }
}
