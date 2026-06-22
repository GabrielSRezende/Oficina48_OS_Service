package br.com.oficina48.infrastructure.messaging.event;

import java.time.LocalDateTime;

public record ExecucaoFinalizadaEvent(
        String sagaId,
        String eventId,
        LocalDateTime occurredAt,
        Long ordemServicoId
) {
}
