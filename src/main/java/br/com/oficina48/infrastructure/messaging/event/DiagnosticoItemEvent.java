package br.com.oficina48.infrastructure.messaging.event;

import java.math.BigDecimal;

public record DiagnosticoItemEvent(
        Long id,
        String nome,
        BigDecimal preco
) {
}
