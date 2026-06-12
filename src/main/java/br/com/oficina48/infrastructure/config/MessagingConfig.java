package br.com.oficina48.infrastructure.config;

import br.com.oficina48.infrastructure.messaging.producer.SqsProducer;
import io.awspring.cloud.sqs.operations.SqsTemplate;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MessagingConfig {

    @Bean
    public SqsProducer sqsProducer(
            SqsTemplate sqsTemplate) {

        return new SqsProducer(sqsTemplate);
    }
}