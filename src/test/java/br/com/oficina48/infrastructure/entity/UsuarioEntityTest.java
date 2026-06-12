package br.com.oficina48.infrastructure.entity;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class UsuarioEntityTest {

    @Test
    void deveSetarERecuperarCampos() {
        UsuarioEntity entity = new UsuarioEntity();
        LocalDateTime agora = LocalDateTime.now();

        PerfilEntity perfil = new PerfilEntity(1L, "ADMIN");
        Set<PerfilEntity> perfis = new HashSet<>();
        perfis.add(perfil);

        entity.setId(1L);
        entity.setNome("Gabriel");
        entity.setEmail("gabriel@email.com");
        entity.setSenha("123456");
        entity.setAtivo(true);
        entity.setCriadoEm(agora);
        entity.setPerfis(perfis);
        entity.setDeletedAt(agora);

        assertEquals(1L, entity.getId());
        assertEquals("Gabriel", entity.getNome());
        assertEquals("gabriel@email.com", entity.getEmail());
        assertEquals("123456", entity.getSenha());
        assertTrue(entity.isAtivo());
        assertEquals(agora, entity.getCriadoEm());
        assertEquals(perfis, entity.getPerfis());
        assertEquals(agora, entity.getDeletedAt());
    }

    @Test
    void deveInicializarPerfisComoVazio() {
        UsuarioEntity entity = new UsuarioEntity();

        assertNotNull(entity.getPerfis());
        assertTrue(entity.getPerfis().isEmpty());
    }
}
