package br.com.oficina48.infrastructure.messaging.event;

public record DiagnosticoFinalizadoEvent(
        Long ordemServicoId
) {
}
