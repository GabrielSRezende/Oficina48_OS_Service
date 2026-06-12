package br.com.oficina48.infrastructure.entity;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class PecaEntityTest {

    @Test
    void deveCriarComConstrutorCompleto() {
        PecaEntity entity = new PecaEntity(
                "Filtro de Ar",
                "FA-123",
                BigDecimal.valueOf(80),
                10
        );

        assertEquals("Filtro de Ar", entity.getNome());
        assertEquals("FA-123", entity.getCodigoFabricante());
        assertEquals(BigDecimal.valueOf(80), entity.getPreco());
        assertEquals(10, entity.getQuantidadeEstoque());
    }

    @Test
    void deveSetarERecuperarCampos() {
        PecaEntity entity = new PecaEntity();
        LocalDateTime agora = LocalDateTime.now();

        entity.setId(1L);
        entity.setNome("Correia");
        entity.setCodigoFabricante("CR-999");
        entity.setPreco(BigDecimal.valueOf(150));
        entity.setQuantidadeEstoque(5);
        entity.setDeletedAt(agora);

        assertEquals(1L, entity.getId());
        assertEquals("Correia", entity.getNome());
        assertEquals("CR-999", entity.getCodigoFabricante());
        assertEquals(BigDecimal.valueOf(150), entity.getPreco());
        assertEquals(5, entity.getQuantidadeEstoque());
        assertEquals(agora, entity.getDeletedAt());
    }
}
