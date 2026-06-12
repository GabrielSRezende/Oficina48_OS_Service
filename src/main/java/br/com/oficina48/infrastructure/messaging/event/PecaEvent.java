package br.com.oficina48.infrastructure.messaging.event;

public record PecaEvent(
        Long id,
        String descricao,
        Integer quantidade
) {
}
