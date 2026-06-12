package br.com.oficina48.infrastructure.entity;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class ItemServicoEntityTest {

    @Test
    void deveSetarERecuperarCampos() {
        ItemServicoEntity entity = new ItemServicoEntity();

        OrdemServicoEntity ordemServico = new OrdemServicoEntity();
        ServicoEntity servico = new ServicoEntity();

        entity.setId(1L);
        entity.setOrdemServico(ordemServico);
        entity.setServico(servico);
        entity.setQuantidade(1);
        entity.setValorUnitario(BigDecimal.valueOf(120.00));

        assertEquals(1L, entity.getId());
        assertEquals(ordemServico, entity.getOrdemServico());
        assertEquals(servico, entity.getServico());
        assertEquals(1, entity.getQuantidade());
        assertEquals(BigDecimal.valueOf(120.00), entity.getValorUnitario());
    }
}
