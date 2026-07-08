package br.com.oficina48.infrastructure.messaging.event;

import br.com.oficina48.domain.enums.*;

import java.time.LocalDateTime;

public record FalhaConsumerEvent (
        String sagaId,
        LocalDateTime occurredAt,
        Long ordemServicoId,
        StatusOrdemServico status,
        String motivoErro
) {
}
