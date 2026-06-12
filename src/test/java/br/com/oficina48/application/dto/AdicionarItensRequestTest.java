package br.com.oficina48.application.dto;

import br.com.oficina48.domain.enums.TipoItemOrdemServico;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class AdicionarItensRequestTest {

    @Test
    void deveCriarRequestCorretamente() {
        var itens = List.of(new ItemQuantidadeRequest(1L, 2.0));

        var request = new AdicionarItensRequest(
                TipoItemOrdemServico.SERVICO,
                itens
        );

        assertThat(request.tipo()).isEqualTo(TipoItemOrdemServico.SERVICO);
        assertThat(request.itens()).hasSize(1);
    }
}
