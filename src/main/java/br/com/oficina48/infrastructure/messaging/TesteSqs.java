package br.com.oficina48.infrastructure.messaging;

import io.awspring.cloud.sqs.operations.SqsTemplate;

public class TesteSqs {

    private final SqsTemplate sqsTemplate;

    public TesteSqs(SqsTemplate sqsTemplate) {
        this.sqsTemplate = sqsTemplate;
    }
}