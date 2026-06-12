package br.com.oficina48.infrastructure.messaging.event;

import java.util.List;

public record DiagnosticoSolicitadoEvent(
        Long ordemServicoId,
        Long veiculoId,
        String placaVeiculo,
        String modeloVeiculo,
        List<ServicoEvent> servicos,
        List<PecaEvent> pecas,
        List<InsumoEvent> insumos
) {
}
