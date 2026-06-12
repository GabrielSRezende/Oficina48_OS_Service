package br.com.oficina48.domain.model;

import br.com.oficina48.infrastructure.exception.BusinessException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class InsumoTest {

    @Test
    void deveCriarInsumoComConstrutorCompleto() {
        Insumo insumo = new Insumo(
                "Óleo Motor",
                "Litro",
                new BigDecimal("35.50"),
                new BigDecimal("10")
        );

        assertNotNull(insumo);
        assertEquals("Óleo Motor", insumo.getNome());
        assertEquals("Litro", insumo.getUnidade());
        assertEquals(new BigDecimal("35.50"), insumo.getPrecoUnitario());
        assertEquals(new BigDecimal("10"), insumo.getQuantidadeEstoque());
    }

    @Test
    void deveAtualizarApenasCamposNaoNulos() {
        Insumo insumo = new Insumo(
                "Filtro de Ar",
                "Unidade",
                new BigDecimal("50.00"),
                new BigDecimal("5")
        );

        insumo.atualizarDados(
                "Filtro de Ar Premium",
                null,
                new BigDecimal("65.00"),
                null
        );

        assertEquals("Filtro de Ar Premium", insumo.getNome());
        assertEquals("Unidade", insumo.getUnidade()); // não alterou
        assertEquals(new BigDecimal("65.00"), insumo.getPrecoUnitario());
        assertEquals(new BigDecimal("5"), insumo.getQuantidadeEstoque()); // não alterou
    }

    @Test
    void naoDeveAlterarNadaQuandoAtualizarDadosReceberTudoNulo() {
        Insumo insumo = new Insumo(
                "Pastilha de Freio",
                "Jogo",
                new BigDecimal("120.00"),
                new BigDecimal("8")
        );

        insumo.atualizarDados(null, null, null, null);

        assertEquals("Pastilha de Freio", insumo.getNome());
        assertEquals("Jogo", insumo.getUnidade());
        assertEquals(new BigDecimal("120.00"), insumo.getPrecoUnitario());
        assertEquals(new BigDecimal("8"), insumo.getQuantidadeEstoque());
    }

    @Test
    void deveBaixarEstoqueComQuantidadeValida() {
        Insumo insumo = new Insumo(
                "Óleo de Freio",
                "Litro",
                new BigDecimal("20.00"),
                new BigDecimal("10")
        );

        insumo.baixarEstoque(new BigDecimal("3"));

        assertEquals(new BigDecimal("7"), insumo.getQuantidadeEstoque());
    }

    @Test
    void deveLancarExcecaoQuandoQuantidadeForNula() {
        Insumo insumo = new Insumo(
                "Graxa",
                "Kg",
                new BigDecimal("15.00"),
                new BigDecimal("5")
        );

        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> insumo.baixarEstoque(null)
        );

        assertEquals("Quantidade inválida para insumo", exception.getMessage());
    }

    @Test
    void deveLancarExcecaoQuandoQuantidadeForZeroOuNegativa() {
        Insumo insumo = new Insumo(
                "Aditivo",
                "Unidade",
                new BigDecimal("30.00"),
                new BigDecimal("5")
        );

        assertThrows(
                BusinessException.class,
                () -> insumo.baixarEstoque(BigDecimal.ZERO)
        );

        assertThrows(
                BusinessException.class,
                () -> insumo.baixarEstoque(new BigDecimal("-1"))
        );
    }

    @Test
    void deveLancarExcecaoQuandoEstoqueForInsuficiente() {
        Insumo insumo = new Insumo(
                "Correia Dentada",
                "Unidade",
                new BigDecimal("200.00"),
                new BigDecimal("2")
        );

        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> insumo.baixarEstoque(new BigDecimal("5"))
        );

        assertTrue(exception.getMessage().contains("Estoque insuficiente"));
        assertTrue(exception.getMessage().contains("Correia Dentada"));
    }
}
