package br.com.oficina48.application.dto;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class OrdemServicoRequestTest {

    @Test
    void deveCriarOrdemServicoRequest() {
        OrdemServicoRequest.ItemRequest item =
                new OrdemServicoRequest.ItemRequest(1L, BigDecimal.ONE);

        OrdemServicoRequest request = new OrdemServicoRequest(
                5L,
                List.of(item),
                List.of(),
                List.of(),
                "Observações"
        );

        assertThat(request.veiculoId()).isEqualTo(5L);
        assertThat(request.servicos()).hasSize(1);
        assertThat(request.pecas()).isEmpty();
        assertThat(request.insumos()).isEmpty();
        assertThat(request.observacoes()).isEqualTo("Observações");

        OrdemServicoRequest.ItemRequest itemResult = request.servicos().get(0);
        assertThat(itemResult.id()).isEqualTo(1L);
        assertThat(itemResult.quantidade()).isEqualByComparingTo(BigDecimal.ONE);
    }
}

