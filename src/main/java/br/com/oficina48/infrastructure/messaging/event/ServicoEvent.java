package br.com.oficina48.infrastructure.messaging.event;

public record ServicoEvent(
        Long id,
        String descricao,
        Integer quantidade
) {
}
