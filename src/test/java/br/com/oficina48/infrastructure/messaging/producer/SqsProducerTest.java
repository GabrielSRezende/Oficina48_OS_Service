package br.com.oficina48.infrastructure.messaging.producer;

import br.com.oficina48.infrastructure.config.QueueProperties;
import br.com.oficina48.infrastructure.messaging.EventMapper;
import br.com.oficina48.infrastructure.messaging.event.DiagnosticoSolicitadoEvent;
import br.com.oficina48.infrastructure.messaging.event.DiagnosticoItemEvent;
import br.com.oficina48.infrastructure.messaging.event.ExecucaoSolicitadaEvent;
import br.com.oficina48.infrastructure.messaging.event.FaturamentoSolicitadoEvent;
import br.com.oficina48.infrastructure.messaging.event.OrcamentoSolicitadoEvent;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.awspring.cloud.sqs.operations.SqsSendOptions;
import io.awspring.cloud.sqs.operations.SqsTemplate;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class SqsProducerTest {

    private static final QueueProperties QUEUE_PROPERTIES = new QueueProperties(
            "diagnostico-solicitado",
            "execucao-solicitada",
            "falha-execution-service",
            "orcamento-reprovado",
            "faturamento-concluido",
            "execucao-finalizada",
            "diagnostico-finalizado",
            "orcamento-aprovado",
            "orcamento-solicitado",
            "faturamento-solicitado",
            "orcamento-reprovado-execution"
    );

    @Test
    void deveEnviarDiagnosticoSolicitadoNaFilaConfigurada() {
        deveEnviarNaFilaConfigurada(
                producer -> producer.enviarDiagnosticoSolicitado(new DiagnosticoSolicitadoEvent(
                        "saga-1",
                        LocalDateTime.now(),
                        10L,
                        20L,
                        "ABC1234",
                        "Modelo X"
                )),
                QUEUE_PROPERTIES.diagnosticoSolicitado()
        );
    }

    @Test
    void deveEnviarOrcamentoSolicitadoNaFilaConfigurada() {
        deveEnviarNaFilaConfigurada(
                producer -> producer.enviarOrcamentoSolicitado(new OrcamentoSolicitadoEvent(
                        "saga-1",
                        LocalDateTime.now(),
                        10L,
                        20L,
                        "ABC1234",
                        new BigDecimal("100.00"),
                        List.of(new DiagnosticoItemEvent("1", "Insumo", new BigDecimal("10.00"), 1)),
                        List.of(new DiagnosticoItemEvent("2", "Peca", new BigDecimal("20.00"), 1)),
                        List.of(new DiagnosticoItemEvent("3", "Servico", new BigDecimal("30.00"), 1))
                )),
                QUEUE_PROPERTIES.orcamentoSolicitado()
        );
    }

    @Test
    void deveEnviarExecucaoSolicitadaNaFilaConfigurada() {
        deveEnviarNaFilaConfigurada(
                producer -> producer.enviarExecucaoSolicitada(new ExecucaoSolicitadaEvent(
                        "saga-1",
                        LocalDateTime.now(),
                        10L
                )),
                QUEUE_PROPERTIES.execucaoSolicitada()
        );
    }

    @Test
    void deveEnviarFaturamentoSolicitadoNaFilaConfigurada() {
        deveEnviarNaFilaConfigurada(
                producer -> producer.enviarFaturamentoSolicitado(new FaturamentoSolicitadoEvent(
                        "saga-1",
                        LocalDateTime.now(),
                        10L,
                        20L,
                        "ABC1234",
                        new BigDecimal("300")
                )),
                QUEUE_PROPERTIES.faturamentoSolicitado()
        );
    }

    private void deveEnviarNaFilaConfigurada(Consumer<SqsProducer> acao, String filaEsperada) {
        SqsTemplate sqsTemplate = mock(SqsTemplate.class);
        EventMapper eventMapper = mock(EventMapper.class);
        SqsProducer producer = new SqsProducer(sqsTemplate, QUEUE_PROPERTIES, eventMapper);

        acao.accept(producer);

        ArgumentCaptor<Consumer<SqsSendOptions<String>>> captor = ArgumentCaptor.forClass(Consumer.class);
        verify(sqsTemplate).send(captor.capture());

        FakeSendOptions options = new FakeSendOptions();
        captor.getValue().accept(options);

        assertEquals(filaEsperada, options.queue);
    }

    private static final class FakeSendOptions implements SqsSendOptions<String> {
        private String queue;

        @Override
        public SqsSendOptions<String> queue(String queue) {
            this.queue = queue;
            return this;
        }

        @Override
        public SqsSendOptions<String> payload(String payload) {
            return this;
        }

        @Override
        public SqsSendOptions<String> header(String name, Object value) {
            return this;
        }

        @Override
        public SqsSendOptions<String> headers(java.util.Map<String, Object> headers) {
            return this;
        }

        @Override
        public SqsSendOptions<String> delaySeconds(Integer delaySeconds) {
            return this;
        }

        @Override
        public SqsSendOptions<String> messageGroupId(String messageGroupId) {
            return this;
        }

        @Override
        public SqsSendOptions<String> messageDeduplicationId(String messageDeduplicationId) {
            return this;
        }
    }
}
