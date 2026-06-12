package br.com.oficina48.domain.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class ItemPecaTest {

    @Test
    void deveCriarItemPecaCorretamente() {
        Peca peca = new Peca();
        peca.setNome("Pastilha de Freio");

        ItemPeca item = new ItemPeca(
                peca,
                2,
                new BigDecimal("150.00")
        );

        assertNotNull(item);
        assertEquals(peca, item.getPeca());
        assertEquals(2, item.getQuantidade());
        assertEquals(new BigDecimal("150.00"), item.getValorUnitario());
    }

    @Test
    void deveCalcularTotalCorretamente() {
        Peca peca = new Peca();
        peca.setNome("Disco de Freio");

        ItemPeca item = new ItemPeca(
                peca,
                4,
                new BigDecimal("200.00")
        );

        BigDecimal total = item.calcularTotal();

        assertEquals(new BigDecimal("800.00"), total);
    }

    @Test
    void devePermitirAlterarDadosDoItemPeca() {
        Peca peca = new Peca();
        peca.setNome("Correia Dentada");

        ItemPeca item = new ItemPeca(
                peca,
                1,
                new BigDecimal("350.00")
        );

        Peca novaPeca = new Peca();
        novaPeca.setNome("Correia Dentada Premium");

        item.setPeca(novaPeca);
        item.setQuantidade(3);
        item.setValorUnitario(new BigDecimal("400.00"));

        assertEquals(novaPeca, item.getPeca());
        assertEquals(3, item.getQuantidade());
        assertEquals(new BigDecimal("400.00"), item.getValorUnitario());
    }
}
