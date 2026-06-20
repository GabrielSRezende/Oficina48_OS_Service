package br.com.oficina48.application.dto;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class PecaRequestTest {

    private Validator validator;

    @BeforeEach
    void setup() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    void deveValidarRequestValido() {
        PecaRequest request = new PecaRequest(
                "Filtro", "ABC123", BigDecimal.TEN, 5
        );
        assertThat(validator.validate(request)).isEmpty();
    }

    @Test
    void deveRetornarErroQuandoCamposInvalidos() {
        PecaRequest request = new PecaRequest(null, null, null, null);

        assertThat(validator.validate(request)).isNotEmpty();
    }

    @Test
    void deveRetornarErroQuandoPrecoOuQuantidadeForemNegativos() {
        PecaRequest request = new PecaRequest("Filtro", "ABC123", new BigDecimal("-1"), -1);

        assertThat(validator.validate(request)).isNotEmpty();
    }
}
