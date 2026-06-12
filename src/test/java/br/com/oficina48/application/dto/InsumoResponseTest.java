package br.com.oficina48.application.dto;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class InsumoResponseTest {

    @Test
    void devePreencherCamposCorretamente() {
        InsumoResponse response = new InsumoResponse(1L,"Óleo","Litro",BigDecimal.TEN,BigDecimal.ONE);


        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.nome()).isEqualTo("Óleo");
        assertThat(response.unidade()).isEqualTo("Litro");
        assertThat(response.precoUnitario()).isEqualByComparingTo(BigDecimal.TEN);
        assertThat(response.quantidadeEstoque()).isEqualByComparingTo(BigDecimal.ONE);
    }
}

