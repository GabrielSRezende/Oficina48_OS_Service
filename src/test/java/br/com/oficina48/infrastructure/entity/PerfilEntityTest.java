package br.com.oficina48.infrastructure.entity;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class PerfilEntityTest {

    @Test
    void deveCriarComConstrutor() {
        PerfilEntity entity = new PerfilEntity(1L, "ADMIN");

        assertEquals(1L, entity.getId());
        assertEquals("ADMIN", entity.getNome());
    }

    @Test
    void deveSetarERecuperarCampos() {
        PerfilEntity entity = new PerfilEntity();
        LocalDateTime agora = LocalDateTime.now();

        entity.setId(2L);
        entity.setNome("USUARIO");
        entity.setDeletedAt(agora);

        assertEquals(2L, entity.getId());
        assertEquals("USUARIO", entity.getNome());
        assertEquals(agora, entity.getDeletedAt());
    }
}
