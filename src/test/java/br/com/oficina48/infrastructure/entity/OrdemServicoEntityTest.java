package br.com.oficina48.infrastructure.entity;

import br.com.oficina48.domain.enums.MotivoErroExecution;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class OrdemServicoEntityTest {

    @Test
    void deveSetarMotivoErroComoString() {
        OrdemServicoEntity entity = new OrdemServicoEntity();

        entity.setMotivoErro(MotivoErroExecution.INSUMOS_INSUFICIENTES);

        assertEquals("INSUMOS_INSUFICIENTES", entity.getMotivoErro());
    }

    @Test
    void naoDeveAlterarMotivoErroQuandoNulo() {
        OrdemServicoEntity entity = new OrdemServicoEntity();

        entity.setMotivoErro(null);

        assertNull(entity.getMotivoErro());
    }
}
