package br.com.oficina48.infrastructure.entity;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class ItemPecaEntityTest {

    @Test
    void deveSetarERecuperarCampos() {
        ItemPecaEntity entity = new ItemPecaEntity();

        OrdemServicoEntity ordemServico = new OrdemServicoEntity();
        PecaEntity peca = new PecaEntity();

        entity.setId(1L);
        entity.setOrdemServico(ordemServico);
        entity.setPeca(peca);
        entity.setQuantidade(2);
        entity.setValorUnitario(BigDecimal.valueOf(50.00));

        assertEquals(1L, entity.getId());
        assertEquals(ordemServico, entity.getOrdemServico());
        assertEquals(peca, entity.getPeca());
        assertEquals(2, entity.getQuantidade());
        assertEquals(BigDecimal.valueOf(50.00), entity.getValorUnitario());
    }
}
