package br.com.oficina48.application.dto;

import br.com.oficina48.domain.model.Servico;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class ServicoResponseTest {

    @Test
    void deveConverterServicoParaResponse() {
        Servico servico = new Servico(1L, "Alinhamento", "Completo", BigDecimal.TEN);

        ServicoResponse response = ServicoResponse.fromModel(servico);

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.nome()).isEqualTo("Alinhamento");
        assertThat(response.descricao()).isEqualTo("Completo");
        assertThat(response.precoBase()).isEqualByComparingTo(BigDecimal.TEN);
    }
}

