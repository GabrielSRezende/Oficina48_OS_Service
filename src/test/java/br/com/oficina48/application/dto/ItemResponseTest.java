package br.com.oficina48.application.dto;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ItemResponseTest {

    @Test
    void deveCriarItemResponse() {
        ItemResponse response = new ItemResponse("Filtro de ar", 1.0);

        assertThat(response.nome()).isEqualTo("Filtro de ar");
        assertThat(response.quantidade()).isEqualTo(1.0);
    }
}

