package br.com.oficina48.application.dto;

import br.com.oficina48.application.dto.OrdemServicoResponse;
import br.com.oficina48.domain.enums.StatusOrdemServico;
import br.com.oficina48.domain.model.*;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class OrdemServicoResponseTest {

    @Test
    void deveConverterOrdemServicoParaResponse() {
        Servico servico = new Servico("Troca de óleo", "Completa", BigDecimal.TEN);
        Peca peca = new Peca("Filtro", "ABC", BigDecimal.valueOf(20), 10);
        Insumo insumo = new Insumo("Óleo", "L", BigDecimal.valueOf(5), BigDecimal.TEN);

        OrdemServico ordem = new OrdemServico();
        ordem.setId(1L);
        ordem.setStatus(StatusOrdemServico.RECEBIDA);
        ordem.setObservacoes("Observação teste");
        ordem.setDataAbertura(LocalDateTime.now());

        ordem.adicionarServico(servico, 1);
        ordem.adicionarPeca(peca, 2);
        ordem.adicionarInsumo(insumo, BigDecimal.valueOf(3));

        OrdemServicoResponse response = OrdemServicoResponse.fromModel(ordem);

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.status()).isEqualTo(StatusOrdemServico.RECEBIDA);
        assertThat(response.valorOrcamento()).isEqualByComparingTo(
                BigDecimal.TEN
                        .add(BigDecimal.valueOf(40))
                        .add(BigDecimal.valueOf(15))
        );

        assertThat(response.servicos()).hasSize(1);
        assertThat(response.pecas()).hasSize(1);
        assertThat(response.insumos()).hasSize(1);

        assertThat(response.servicos().get(0).nome()).isEqualTo("Troca de óleo");
        assertThat(response.pecas().get(0).nome()).isEqualTo("Filtro");
        assertThat(response.insumos().get(0).nome()).isEqualTo("Óleo");
    }

    @Test
    void deveRetornarVeiculoIdNullQuandoNaoExistirVeiculo() {
        OrdemServico ordem = new OrdemServico();
        ordem.setId(2L);

        OrdemServicoResponse response = OrdemServicoResponse.fromModel(ordem);

        assertThat(response.veiculoId()).isNull();
    }
}
