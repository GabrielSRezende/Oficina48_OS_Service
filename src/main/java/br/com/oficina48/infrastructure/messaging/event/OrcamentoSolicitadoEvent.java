package br.com.oficina48.infrastructure.messaging.event;

import java.time.LocalDateTime;
import java.math.BigDecimal;

public record OrcamentoSolicitadoEvent(
        String sagaId,
        LocalDateTime occurredAt,
        Long ordemServicoId,
        Long veiculoId,
        String placaVeiculo,
        BigDecimal valorTotal
) {
}
