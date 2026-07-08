package br.com.oficina48.infrastructure.config;

import br.com.oficina48.infrastructure.messaging.producer.SqsProducer;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.awspring.cloud.sqs.operations.SqsTemplate;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MessagingConfig {

    @Bean
    @ConditionalOnProperty(
            name = "app.messaging.sqs.enabled",
            havingValue = "true",
            matchIfMissing = true
    )
    public SqsProducer sqsProducer(
            SqsTemplate sqsTemplate,
            ObjectMapper objectMapper,
            QueueProperties queueProperties) {
        return new SqsProducer(sqsTemplate, objectMapper, queueProperties);
    }

    @Bean
    @ConditionalOnProperty(
            name = "app.messaging.sqs.enabled",
            havingValue = "false"
    )
    public SqsProducer sqsProducerDisabled() {
        return SqsProducer.disabled();
    }
}
