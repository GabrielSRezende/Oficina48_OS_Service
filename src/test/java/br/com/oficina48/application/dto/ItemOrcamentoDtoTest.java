package br.com.oficina48.application.dto;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class ItemOrcamentoDtoTest {

    @Test
    void deveCriarItemOrcamentoCorretamente() {
        ItemOrcamentoDto dto = new ItemOrcamentoDto(
                "Troca de óleo",
                BigDecimal.ONE,
                BigDecimal.TEN,
                BigDecimal.TEN
        );

        assertThat(dto.nome()).isEqualTo("Troca de óleo");
        assertThat(dto.quantidade()).isEqualByComparingTo(BigDecimal.ONE);
        assertThat(dto.valorUnitario()).isEqualByComparingTo(BigDecimal.TEN);
        assertThat(dto.subtotal()).isEqualByComparingTo(BigDecimal.TEN);
    }
}

