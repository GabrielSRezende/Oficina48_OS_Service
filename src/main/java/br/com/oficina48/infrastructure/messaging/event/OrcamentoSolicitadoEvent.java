package br.com.oficina48.infrastructure.messaging.event;

import java.time.LocalDateTime;

public record OrcamentoSolicitadoEvent(
        String sagaId,
        LocalDateTime occurredAt,
        Long ordemServicoId,
        Long veiculoId,
        String placaVeiculo
) {
}
