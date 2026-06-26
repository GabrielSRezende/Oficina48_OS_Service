package br.com.oficina48.infrastructure.messaging.event;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrcamentoSolicitadoEvent(
        String sagaId,
        String eventId,
        LocalDateTime occurredAt,
        Long ordemServicoId,
        Long veiculoId,
        String placaVeiculo,
        List<ItemOrcamentoEvent> servicos,
        List<ItemOrcamentoEvent> pecas,
        List<ItemOrcamentoEvent> insumos,
        BigDecimal valorTotal
) {
}
