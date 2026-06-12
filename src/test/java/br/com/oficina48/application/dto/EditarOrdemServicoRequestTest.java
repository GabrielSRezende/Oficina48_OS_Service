package br.com.oficina48.application.dto;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class EditarOrdemServicoRequestTest {

    @Test
    void deveCriarRequestComItens() {
        var item = new EditarOrdemServicoRequest.ItemRequest(
                1L,
                BigDecimal.TEN
        );

        var request = new EditarOrdemServicoRequest(
                2L,
                "Observação teste",
                List.of(item),
                List.of(),
                List.of()
        );

        assertThat(request.veiculoId()).isEqualTo(2L);
        assertThat(request.servicos()).hasSize(1);
        assertThat(request.servicos().get(0).quantidade())
                .isEqualByComparingTo(BigDecimal.TEN);
    }
}

