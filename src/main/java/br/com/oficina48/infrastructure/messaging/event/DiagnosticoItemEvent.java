package br.com.oficina48.infrastructure.messaging.event;

import java.math.BigDecimal;

public record DiagnosticoItemEvent(
        String id,
        String nome,
        BigDecimal preco,
        Integer quantidade
) {
}
