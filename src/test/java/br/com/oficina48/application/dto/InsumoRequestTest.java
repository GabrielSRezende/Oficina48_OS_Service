package br.com.oficina48.application.dto;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class InsumoRequestTest extends ValidationTestBase {

    @Test
    void naoDeveGerarViolacoesQuandoValido() {
        InsumoRequest request = new InsumoRequest("Óleo", "Litro", BigDecimal.TEN, BigDecimal.ONE);

        var violations = validator.validate(request);

        assertThat(violations).isEmpty();
    }
}

