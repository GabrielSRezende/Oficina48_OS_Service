package br.com.oficina48.infrastructure.messaging.event;

import java.math.BigDecimal;

public record ItemFaturamentoEvent(
        String nome,
        BigDecimal quantidade,
        BigDecimal valorUnitario,
        BigDecimal subtotal
) {
}
