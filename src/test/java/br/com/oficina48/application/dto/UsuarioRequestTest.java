package br.com.oficina48.application.dto;

import br.com.oficina48.domain.model.Perfil;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class UsuarioRequestTest {

    private Validator validator;

    @BeforeEach
    void setup() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    void deveValidarUsuarioRequestValido() {
        UsuarioRequest request = new UsuarioRequest("Gabriel", "gabriel@email.com", "Senha@123", Set.of(2L, 10L));


        assertThat(validator.validate(request)).isEmpty();
    }

    @Test
    void deveRetornarErroQuandoCamposObrigatoriosNaoInformados() {
        UsuarioRequest request = new UsuarioRequest(null, null, null, null);

        assertThat(validator.validate(request)).isNotEmpty();
    }

    @Test
    void deveRetornarErroQuandoEmailInvalidoOuSenhaCurta() {
        UsuarioRequest request = new UsuarioRequest("Gabriel", "email_invalido", "123", Set.of(1L));

        assertThat(validator.validate(request)).isNotEmpty();
    }
}
