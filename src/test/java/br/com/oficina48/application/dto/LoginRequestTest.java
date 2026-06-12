package br.com.oficina48.application.dto;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class LoginRequestTest {

    @Test
    void devePreencherLoginRequest() {
        LoginRequest request = new LoginRequest("teste@email.com", "123456");

        assertThat(request.email()).isEqualTo("teste@email.com");
        assertThat(request.senha()).isEqualTo("123456");
    }
}

