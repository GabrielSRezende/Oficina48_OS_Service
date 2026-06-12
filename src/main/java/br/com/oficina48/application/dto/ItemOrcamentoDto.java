package br.com.oficina48.application.dto;

import java.math.BigDecimal;

public record ItemOrcamentoDto(
        String nome,
        BigDecimal quantidade,
        BigDecimal valorUnitario,
        BigDecimal subtotal
) {
}
