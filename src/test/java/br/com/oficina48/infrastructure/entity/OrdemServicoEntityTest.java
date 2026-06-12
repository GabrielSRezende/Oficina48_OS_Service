package br.com.oficina48.infrastructure.entity;

import br.com.oficina48.domain.enums.StatusOrdemServico;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class OrdemServicoEntityTest {

    @Test
    void deveSetarERecuperarCampos() {
        OrdemServicoEntity entity = new OrdemServicoEntity();
        VeiculoEntity veiculo = new VeiculoEntity();
        LocalDateTime agora = LocalDateTime.now();

        entity.setId(1L);
        entity.setVeiculo(veiculo);
        entity.setStatus(StatusOrdemServico.RECEBIDA);
        entity.setObservacoes("Troca de óleo");
        entity.setDataAbertura(agora);
        entity.setDataFechamento(agora);
        entity.setValorOrcamento(BigDecimal.valueOf(300));
        entity.setDeletedAt(agora);

        assertEquals(1L, entity.getId());
        assertEquals(veiculo, entity.getVeiculo());
        assertEquals(StatusOrdemServico.RECEBIDA, entity.getStatus());
        assertEquals("Troca de óleo", entity.getObservacoes());
        assertEquals(agora, entity.getDataAbertura());
        assertEquals(agora, entity.getDataFechamento());
        assertEquals(BigDecimal.valueOf(300), entity.getValorOrcamento());
        assertEquals(agora, entity.getDeletedAt());
        assertNotNull(entity.getItensServico());
        assertNotNull(entity.getItensPeca());
        assertNotNull(entity.getItensInsumo());
    }
}
