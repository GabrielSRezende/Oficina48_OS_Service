package br.com.oficina48.domain.model;

import br.com.oficina48.infrastructure.exception.BusinessException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class PecaTest {

    @Test
    void deveCriarPecaComConstrutorCompleto() {
        Peca peca = new Peca(
                "Filtro de Combustível",
                "FC123",
                new BigDecimal("75.00"),
                10
        );

        assertEquals("Filtro de Combustível", peca.getNome());
        assertEquals("FC123", peca.getCodigoFabricante());
        assertEquals(new BigDecimal("75.00"), peca.getPreco());
        assertEquals(10, peca.getQuantidadeEstoque());
    }

    @Test
    void deveAtualizarApenasCamposNaoNulos() {
        Peca peca = new Peca(
                "Correia",
                "CR001",
                new BigDecimal("120.00"),
                5
        );

        peca.atualizarDados(
                "Correia Dentada",
                null,
                new BigDecimal("150.00"),
                8
        );

        assertEquals("Correia Dentada", peca.getNome());
        assertEquals("CR001", peca.getCodigoFabricante());
        assertEquals(new BigDecimal("150.00"), peca.getPreco());
        assertEquals(8, peca.getQuantidadeEstoque());
    }

    @Test
    void deveBaixarEstoqueCorretamente() {
        Peca peca = new Peca(
                "Pastilha de Freio",
                "PF999",
                new BigDecimal("200.00"),
                10
        );

        peca.baixarEstoque(4);

        assertEquals(6, peca.getQuantidadeEstoque());
    }

    @Test
    void deveLancarExcecaoQuandoQuantidadeForInvalida() {
        Peca peca = new Peca(
                "Amortecedor",
                "AM123",
                new BigDecimal("500.00"),
                5
        );

        assertThrows(
                BusinessException.class,
                () -> peca.baixarEstoque(0)
        );

        assertThrows(
                BusinessException.class,
                () -> peca.baixarEstoque(-1)
        );
    }

    @Test
    void deveLancarExcecaoQuandoEstoqueForInsuficiente() {
        Peca peca = new Peca(
                "Bateria",
                "BT777",
                new BigDecimal("600.00"),
                2
        );

        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> peca.baixarEstoque(5)
        );

        assertTrue(exception.getMessage().contains("Estoque insuficiente"));
        assertTrue(exception.getMessage().contains("Bateria"));
    }
}
