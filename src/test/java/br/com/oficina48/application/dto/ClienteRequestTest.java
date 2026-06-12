package br.com.oficina48.application.dto;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ClienteRequestTest {

    @Test
    void devePermitirPreencherCampos() {
        ClienteRequest request = new ClienteRequest("João", "12345678900", "11999999999", 10L);

        assertThat(request.nome()).isEqualTo("João");
        assertThat(request.documento()).isEqualTo("12345678900");
        assertThat(request.usuarioId()).isEqualTo(10L);
    }
}

