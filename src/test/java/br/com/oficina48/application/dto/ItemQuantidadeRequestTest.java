package br.com.oficina48.application.dto;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ItemQuantidadeRequestTest {

    @Test
    void deveCriarItemQuantidade() {
        ItemQuantidadeRequest request = new ItemQuantidadeRequest(1L, 2.5);

        assertThat(request.id()).isEqualTo(1L);
        assertThat(request.quantidade()).isEqualTo(2.5);
    }
}

