package br.com.oficina48.application.dto;

import br.com.oficina48.domain.enums.StatusOrdemServico;
import br.com.oficina48.domain.model.OrdemServico;
import br.com.oficina48.domain.model.Veiculo;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class OrdemServicoResponseTest {

    @Test
    void deveConverterModeloParaResponse() {
        Veiculo veiculo = new Veiculo();
        veiculo.setId(7L);

        OrdemServico ordemServico = new OrdemServico();
        ordemServico.setId(1L);
        ordemServico.setVeiculo(veiculo);
        ordemServico.setStatus(StatusOrdemServico.RECEBIDA);
        ordemServico.setObservacoes("obs");
        ordemServico.setDataAbertura(LocalDateTime.now().minusDays(1));
        ordemServico.setDataFechamento(LocalDateTime.now());

        OrdemServicoResponse response = OrdemServicoResponse.fromModel(ordemServico);

        assertEquals(1L, response.id());
        assertEquals(7L, response.veiculoId());
        assertEquals(StatusOrdemServico.RECEBIDA, response.status());
        assertEquals("obs", response.observacoes());
        assertEquals(ordemServico.getDataAbertura(), response.dataAbertura());
        assertEquals(ordemServico.getDataFechamento(), response.dataFechamento());
    }

    @Test
    void devePermitirVeiculoNulo() {
        OrdemServico ordemServico = new OrdemServico();
        ordemServico.setId(2L);

        OrdemServicoResponse response = OrdemServicoResponse.fromModel(ordemServico);

        assertEquals(2L, response.id());
        assertNull(response.veiculoId());
    }
}
