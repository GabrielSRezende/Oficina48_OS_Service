package br.com.oficina48.infrastructure.messaging.event;

import java.time.LocalDateTime;
import java.util.List;

public record DiagnosticoFinalizadoEvent(
        String sagaId,
        String eventId,
        LocalDateTime occurredAt,
        Long ordemServicoId,
        Long veiculoId,
        String placaVeiculo,
        String modeloVeiculo,
        List<DiagnosticoItemEvent> insumos,
        List<DiagnosticoItemEvent> pecas,
        List<DiagnosticoItemEvent> servicos
) {
}
