package br.com.oficina48.application.dto;

import br.com.oficina48.domain.enums.Combustivel;
import br.com.oficina48.domain.enums.Cor;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class VeiculoRequestTest {

    private Validator validator;

    @BeforeEach
    void setup() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    void devePreencherVeiculoRequest() {
        VeiculoRequest request = new VeiculoRequest( "Fiat", "Uno", 2020, "ABC-1234", Cor.PRETO, Combustivel.GASOLINA, 50000, "123456789", 10L);

        assertThat(request.marca()).isEqualTo("Fiat");
        assertThat(request.modelo()).isEqualTo("Uno");
        assertThat(request.ano()).isEqualTo(2020);
        assertThat(request.placa()).isEqualTo("ABC-1234");
        assertThat(request.cor()).isEqualTo(Cor.PRETO);
        assertThat(request.combustivel()).isEqualTo(Combustivel.GASOLINA);
        assertThat(request.quilometragem()).isEqualTo(50000);
        assertThat(request.renavam()).isEqualTo("123456789");
        assertThat(request.clienteId()).isEqualTo(10L);
    }

    @Test
    void deveRetornarErroQuandoCamposObrigatoriosForemInvalidos() {
        VeiculoRequest request = new VeiculoRequest("", "", 1800, "", null, null, -1, "", null);

        assertThat(validator.validate(request)).isNotEmpty();
    }
}
