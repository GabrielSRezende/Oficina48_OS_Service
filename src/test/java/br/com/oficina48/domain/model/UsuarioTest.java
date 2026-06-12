package br.com.oficina48.domain.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.*;

class UsuarioTest {

    @Test
    void deveCriarUsuarioComConstrutorSimples() {
        Usuario usuario = new Usuario(
                "Gabriel",
                "gabriel@email.com",
                "123456"
        );

        assertEquals("Gabriel", usuario.getNome());
        assertEquals("gabriel@email.com", usuario.getEmail());
        assertEquals("123456", usuario.getSenha());
        assertTrue(usuario.isAtivo());
        assertNotNull(usuario.getCriadoEm());
        assertTrue(usuario.getPerfis().isEmpty());
    }

    @Test
    void deveCriarUsuarioComConstrutorCompleto() {
        Perfil perfil = new Perfil("ADMIN");

        HashSet<Perfil> perfis = new HashSet<>();
        perfis.add(perfil);

        LocalDateTime data = LocalDateTime.now();

        Usuario usuario = new Usuario(
                1L,
                "Admin",
                "admin@email.com",
                "senha",
                false,
                perfis,
                data
        );

        assertEquals(1L, usuario.getId());
        assertFalse(usuario.isAtivo());
        assertEquals(1, usuario.getPerfis().size());
        assertEquals(data, usuario.getCriadoEm());
    }

    @Test
    void deveAdicionarERemoverPerfil() {
        Usuario usuario = new Usuario(
                "User",
                "user@email.com",
                "senha"
        );

        Perfil perfil = new Perfil("USUARIO");

        usuario.adicionarPerfil(perfil);
        assertEquals(1, usuario.getPerfis().size());

        usuario.removerPerfil(perfil);
        assertTrue(usuario.getPerfis().isEmpty());
    }

    @Test
    void deveAtualizarDadosParcialmente() {
        Usuario usuario = new Usuario(
                "João",
                "joao@email.com",
                "senha"
        );

        usuario.atualizarDados("João Silva", null);

        assertEquals("João Silva", usuario.getNome());
        assertEquals("joao@email.com", usuario.getEmail());
    }

    @Test
    void devePermitirAlterarStatusAtivo() {
        Usuario usuario = new Usuario(
                "Maria",
                "maria@email.com",
                "senha"
        );

        usuario.setAtivo(false);

        assertFalse(usuario.isAtivo());
    }
}
