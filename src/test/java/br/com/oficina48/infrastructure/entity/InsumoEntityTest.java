package br.com.oficina48.infrastructure.entity;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class InsumoEntityTest {

    @Test
    void deveCriarComConstrutorPadrao() {
        InsumoEntity entity = new InsumoEntity();

        assertNotNull(entity);
    }

    @Test
    void deveCriarComConstrutorCompleto() {
        InsumoEntity entity = new InsumoEntity(
                "Óleo",
                "Litro",
                BigDecimal.valueOf(35.50),
                BigDecimal.valueOf(10)
        );

        assertEquals("Óleo", entity.getNome());
        assertEquals("Litro", entity.getUnidade());
        assertEquals(BigDecimal.valueOf(35.50), entity.getPrecoUnitario());
        assertEquals(BigDecimal.valueOf(10), entity.getQuantidadeEstoque());
    }

    @Test
    void deveSetarERecuperarCampos() {
        InsumoEntity entity = new InsumoEntity();
        LocalDateTime agora = LocalDateTime.now();

        entity.setId(1L);
        entity.setNome("Filtro");
        entity.setUnidade("Unidade");
        entity.setPrecoUnitario(BigDecimal.TEN);
        entity.setQuantidadeEstoque(BigDecimal.ONE);
        entity.setDeletedAt(agora);

        assertEquals(1L, entity.getId());
        assertEquals("Filtro", entity.getNome());
        assertEquals("Unidade", entity.getUnidade());
        assertEquals(BigDecimal.TEN, entity.getPrecoUnitario());
        assertEquals(BigDecimal.ONE, entity.getQuantidadeEstoque());
        assertEquals(agora, entity.getDeletedAt());
    }
}
