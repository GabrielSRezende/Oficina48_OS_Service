package br.com.oficina48.application.dto;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class OrcamentoArquivoDtoTest {

    @Test
    void deveCriarOrcamentoArquivoDto() {
        ItemOrcamentoDto item = new ItemOrcamentoDto(
                "Troca de óleo",
                BigDecimal.ONE,
                BigDecimal.TEN,
                BigDecimal.TEN
        );

        OrcamentoArquivoDto dto = new OrcamentoArquivoDto(
                10L,
                "João",
                List.of(item),
                List.of(),
                List.of(),
                BigDecimal.TEN
        );

        assertThat(dto.ordemServicoId()).isEqualTo(10L);
        assertThat(dto.nomeCliente()).isEqualTo("João");
        assertThat(dto.servicos()).hasSize(1);
        assertThat(dto.valorTotal()).isEqualByComparingTo(BigDecimal.TEN);
    }
}

