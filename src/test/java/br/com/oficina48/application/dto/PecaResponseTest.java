package br.com.oficina48.application.dto;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class PecaResponseTest {

    @Test
    void devePreencherCampos() {
        PecaResponse response = new PecaResponse(1L, "Filtro", "ABC", BigDecimal.TEN, 10);

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.nome()).isEqualTo("Filtro");
        assertThat(response.codigoFabricante()).isEqualTo("ABC");
        assertThat(response.preco()).isEqualByComparingTo(BigDecimal.TEN);
        assertThat(response.quantidadeEstoque()).isEqualTo(10);
    }
}

