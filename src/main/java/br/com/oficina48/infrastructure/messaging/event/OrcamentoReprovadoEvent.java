package br.com.oficina48.infrastructure.messaging.event;

import br.com.oficina48.domain.enums.MotivoErroBilling;

public record OrcamentoReprovadoEvent(
        Long ordemServicoId,
        String sagaId,
        MotivoErroBilling motivoErro
) {
}
