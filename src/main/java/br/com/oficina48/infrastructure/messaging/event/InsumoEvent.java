package br.com.oficina48.infrastructure.messaging.event;

import java.math.BigDecimal;

public record InsumoEvent(
        Long id,
        String descricao,
        BigDecimal quantidade
) {
}