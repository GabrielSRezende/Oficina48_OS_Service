package br.com.oficina48.domain.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PerfilTest {

    @Test
    void deveCriarPerfilComIdENome() {
        Perfil perfil = new Perfil(1L, "ADMIN");

        assertEquals(1L, perfil.getId());
        assertEquals("ADMIN", perfil.getNome());
    }

    @Test
    void deveCriarPerfilApenasComNome() {
        Perfil perfil = new Perfil("USUARIO");

        assertNull(perfil.getId());
        assertEquals("USUARIO", perfil.getNome());
    }

    @Test
    void deveAlterarNomeDoPerfil() {
        Perfil perfil = new Perfil("OPERADOR");

        perfil.alterarNome("GERENTE");

        assertEquals("GERENTE", perfil.getNome());
    }
}
