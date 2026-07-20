package br.com.oficina48.application.dto;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class EditarOrdemServicoRequestTest {

    @Test
    void deveConverterParaInput() {
        EditarOrdemServicoRequest request = new EditarOrdemServicoRequest(10L, "obs");

        EditarOrdemServicoInput input = request.toInput();

        assertEquals(10L, input.veiculoId());
        assertEquals("obs", input.observacoes());
    }
}
