package br.com.oficina48.infrastructure.messaging.event;

import java.time.LocalDateTime;
import java.util.List;

public record DiagnosticoSolicitadoEvent(
        String sagaId,
        String eventId,
        LocalDateTime occurredAt,
        Long ordemServicoId,
        Long veiculoId,
        String placaVeiculo,
        String modeloVeiculo,
        List<ServicoEvent> servicos,
        List<PecaEvent> pecas,
        List<InsumoEvent> insumos
) {
}
