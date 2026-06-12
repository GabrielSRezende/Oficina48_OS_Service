package br.com.oficina48.domain.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class ServicoTest {

    @Test
    void deveCriarServicoComConstrutorCompleto() {
        Servico servico = new Servico(
                1L,
                "Alinhamento",
                "Alinhamento e balanceamento",
                new BigDecimal("120.00")
        );

        assertEquals(1L, servico.getId());
        assertEquals("Alinhamento", servico.getNome());
        assertEquals("Alinhamento e balanceamento", servico.getDescricao());
        assertEquals(new BigDecimal("120.00"), servico.getPrecoBase());
    }

    @Test
    void deveCriarServicoSemId() {
        Servico servico = new Servico(
                "Troca de Óleo",
                "Substituição do óleo do motor",
                new BigDecimal("80.00")
        );

        assertNull(servico.getId());
        assertEquals("Troca de Óleo", servico.getNome());
        assertEquals("Substituição do óleo do motor", servico.getDescricao());
        assertEquals(new BigDecimal("80.00"), servico.getPrecoBase());
    }

    @Test
    void deveAtualizarApenasCamposNaoNulos() {
        Servico servico = new Servico(
                "Revisão",
                "Revisão básica",
                new BigDecimal("300.00")
        );

        servico.atualizarDados(
                "Revisão Completa",
                null,
                new BigDecimal("450.00")
        );

        assertEquals("Revisão Completa", servico.getNome());
        assertEquals("Revisão básica", servico.getDescricao());
        assertEquals(new BigDecimal("450.00"), servico.getPrecoBase());
    }

    @Test
    void naoDeveAlterarNadaQuandoAtualizarDadosReceberTudoNulo() {
        Servico servico = new Servico(
                "Balanceamento",
                "Balanceamento simples",
                new BigDecimal("100.00")
        );

        servico.atualizarDados(null, null, null);

        assertEquals("Balanceamento", servico.getNome());
        assertEquals("Balanceamento simples", servico.getDescricao());
        assertEquals(new BigDecimal("100.00"), servico.getPrecoBase());
    }

    @Test
    void devePermitirAlterarDadosViaSetters() {
        Servico servico = new Servico();

        servico.setNome("Lavagem");
        servico.setDescricao("Lavagem completa");
        servico.setPrecoBase(new BigDecimal("60.00"));

        assertEquals("Lavagem", servico.getNome());
        assertEquals("Lavagem completa", servico.getDescricao());
        assertEquals(new BigDecimal("60.00"), servico.getPrecoBase());
    }
}
