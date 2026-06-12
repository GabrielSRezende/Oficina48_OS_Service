package br.com.oficina48.domain.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class ItemInsumoTest {

    @Test
    void deveCriarItemInsumoCorretamente() {
        Insumo insumo = new Insumo(
                "Óleo Motor",
                "Litro",
                new BigDecimal("30.00"),
                new BigDecimal("10")
        );

        ItemInsumo item = new ItemInsumo(
                insumo,
                new BigDecimal("2"),
                new BigDecimal("35.00")
        );

        assertNotNull(item);
        assertEquals(insumo, item.getInsumo());
        assertEquals(new BigDecimal("2"), item.getQuantidade());
        assertEquals(new BigDecimal("35.00"), item.getValorUnitario());
    }

    @Test
    void deveCalcularTotalCorretamente() {
        Insumo insumo = new Insumo(
                "Filtro de Óleo",
                "Unidade",
                new BigDecimal("20.00"),
                new BigDecimal("5")
        );

        ItemInsumo item = new ItemInsumo(
                insumo,
                new BigDecimal("3"),
                new BigDecimal("15.50")
        );

        BigDecimal total = item.calcularTotal();

        assertEquals(new BigDecimal("46.50"), total);
    }

    @Test
    void devePermitirAlterarDadosDoItemInsumo() {
        Insumo insumo = new Insumo(
                "Graxa",
                "Kg",
                new BigDecimal("10.00"),
                new BigDecimal("20")
        );

        ItemInsumo item = new ItemInsumo(
                insumo,
                BigDecimal.ONE,
                new BigDecimal("12.00")
        );

        Insumo novoInsumo = new Insumo(
                "Graxa Premium",
                "Kg",
                new BigDecimal("18.00"),
                new BigDecimal("15")
        );

        item.setInsumo(novoInsumo);
        item.setQuantidade(new BigDecimal("4"));
        item.setValorUnitario(new BigDecimal("20.00"));

        assertEquals(novoInsumo, item.getInsumo());
        assertEquals(new BigDecimal("4"), item.getQuantidade());
        assertEquals(new BigDecimal("20.00"), item.getValorUnitario());
    }
}
