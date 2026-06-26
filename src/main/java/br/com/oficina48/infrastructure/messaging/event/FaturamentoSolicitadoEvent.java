package br.com.oficina48.infrastructure.messaging.event;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record FaturamentoSolicitadoEvent(
        String sagaId,
        String eventId,
        LocalDateTime occurredAt,
        Long ordemServicoId,
        Long veiculoId,
        String placaVeiculo,
        List<ItemFaturamentoEvent> servicos,
        List<ItemFaturamentoEvent> pecas,
        List<ItemFaturamentoEvent> insumos,
        BigDecimal valorTotal
) {
}

