package br.com.oficina48.application.dto;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class ClienteResponseTest {

    @Test
    void devePopularResponseCorretamente() {
        ClienteResponse response = new ClienteResponse(1L,"Maria","98765432100","11888888888", LocalDateTime.now(),5L);

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.nome()).isEqualTo("Maria");
        assertThat(response.usuarioId()).isEqualTo(5L);
    }
}

