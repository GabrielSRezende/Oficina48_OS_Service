package br.com.oficina48.infrastructure.messaging.event;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;
import java.util.List;

public record DiagnosticoSolicitadoEvent(
        String sagaId,
        String eventId,
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSSSS", shape = JsonFormat.Shape.STRING)
        LocalDateTime occurredAt,
        Long ordemServicoId
//        Long veiculoId,
//        String placaVeiculo,
//        String modeloVeiculo,
//        List<ServicoEvent> servicos,
//        List<PecaEvent> pecas,
//        List<InsumoEvent> insumos
) {
}
