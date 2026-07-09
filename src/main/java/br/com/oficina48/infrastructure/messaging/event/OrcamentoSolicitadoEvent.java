package br.com.oficina48.infrastructure.messaging.event;

import java.time.LocalDateTime;
import java.math.BigDecimal;
import java.util.List;

public record OrcamentoSolicitadoEvent(
        String sagaId,
        LocalDateTime occurredAt,
        Long ordemServicoId,
        Long veiculoId,
        String placaVeiculo,
        BigDecimal valorTotal,
        List<DiagnosticoItemEvent> insumos,
        List<DiagnosticoItemEvent> pecas,
        List<DiagnosticoItemEvent> servicos
) {
}
