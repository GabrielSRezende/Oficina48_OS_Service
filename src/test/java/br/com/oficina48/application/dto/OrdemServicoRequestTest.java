package br.com.oficina48.application.dto;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class OrdemServicoRequestTest {

    @Test
    void deveConverterParaInput() {
        OrdemServicoRequest request = new OrdemServicoRequest(20L, "diagnosticar");

        OrdemServicoInput input = request.toInput();

        assertEquals(20L, input.veiculoId());
        assertEquals("diagnosticar", input.observacoes());
    }
}
