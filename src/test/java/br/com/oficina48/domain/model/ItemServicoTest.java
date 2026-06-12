package br.com.oficina48.domain.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class ItemServicoTest {

    @Test
    void deveCriarItemServicoCorretamente() {
        Servico servico = new Servico();
        servico.setNome("Troca de Óleo");

        ItemServico item = new ItemServico(
                servico,
                2,
                new BigDecimal("100.00")
        );

        assertNotNull(item);
        assertEquals(servico, item.getServico());
        assertEquals(2, item.getQuantidade());
        assertEquals(new BigDecimal("100.00"), item.getValorUnitario());
    }

    @Test
    void deveCalcularTotalCorretamente() {
        Servico servico = new Servico();
        servico.setNome("Alinhamento");

        ItemServico item = new ItemServico(
                servico,
                3,
                new BigDecimal("80.00")
        );

        assertEquals(new BigDecimal("240.00"), item.calcularTotal());
    }

    @Test
    void devePermitirAlterarDadosDoItemServico() {
        Servico servico = new Servico();
        servico.setNome("Balanceamento");

        ItemServico item = new ItemServico(
                servico,
                1,
                new BigDecimal("50.00")
        );

        Servico novoServico = new Servico();
        novoServico.setNome("Balanceamento Premium");

        item.setServico(novoServico);
        item.setQuantidade(4);
        item.setValorUnitario(new BigDecimal("75.00"));

        assertEquals(novoServico, item.getServico());
        assertEquals(4, item.getQuantidade());
        assertEquals(new BigDecimal("75.00"), item.getValorUnitario());
    }

    @Test
    void deveIniciarEFinalizarExecucao() {
        Servico servico = new Servico();
        servico.setNome("Revisão");

        ItemServico item = new ItemServico(
                servico,
                1,
                new BigDecimal("200.00")
        );

        item.iniciarExecucao();
        item.finalizarExecucao();

        assertNotNull(item);
    }
}
