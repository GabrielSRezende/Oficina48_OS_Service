package br.com.oficina48.infrastructure.entity;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class ClienteEntityTest {

    @Test
    void deveSetarERecuperarCampos() {
        ClienteEntity entity = new ClienteEntity();

        UsuarioEntity usuario = new UsuarioEntity();
        LocalDateTime agora = LocalDateTime.now();

        entity.setId(1L);
        entity.setNome("João");
        entity.setDocumento("12345678900");
        entity.setTelefone("11999999999");
        entity.setDataCadastro(agora);
        entity.setDeletedAt(agora);
        entity.setUsuario(usuario);

        assertEquals(1L, entity.getId());
        assertEquals("João", entity.getNome());
        assertEquals("12345678900", entity.getDocumento());
        assertEquals("11999999999", entity.getTelefone());
        assertEquals(agora, entity.getDataCadastro());
        assertEquals(agora, entity.getDeletedAt());
        assertEquals(usuario, entity.getUsuario());
    }
}

