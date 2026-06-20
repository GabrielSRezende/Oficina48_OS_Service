package br.com.oficina48.application.dto;

import br.com.oficina48.domain.model.Servico;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class ServicoRequestTest {

    private Validator validator;

    @BeforeEach
    void setup() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    void deveCriarServicoModel() {
        ServicoRequest request = new ServicoRequest(
                "Alinhamento",
                "Alinhamento completo",
                BigDecimal.valueOf(100)
        );

        Servico servico = request.createModel();

        assertThat(servico.getNome()).isEqualTo("Alinhamento");
        assertThat(servico.getDescricao()).isEqualTo("Alinhamento completo");
        assertThat(servico.getPrecoBase()).isEqualByComparingTo(BigDecimal.valueOf(100));
    }

    @Test
    void deveValidarRequestValido() {
        ServicoRequest request = new ServicoRequest(
                "Alinhamento",
                "Completo",
                BigDecimal.TEN
        );

        assertThat(validator.validate(request)).isEmpty();
    }

    @Test
    void deveRetornarErroQuandoPrecoForNegativo() {
        ServicoRequest request = new ServicoRequest(
                "Alinhamento",
                "Completo",
                BigDecimal.valueOf(-1)
        );

        assertThat(validator.validate(request)).isNotEmpty();
    }
}
