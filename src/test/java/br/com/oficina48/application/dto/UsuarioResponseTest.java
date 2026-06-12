package br.com.oficina48.application.dto;

import br.com.oficina48.domain.model.Perfil;
import org.assertj.core.api.AbstractCollectionAssert;
import org.assertj.core.api.ObjectAssert;
import org.junit.jupiter.api.Test;

import java.util.Collection;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class UsuarioResponseTest {

    @Test
    void devePreencherUsuarioResponse() {
        UsuarioResponse response = new UsuarioResponse(1L, "Gabriel", "gabriel@email.com", true, Set.of("ADMIN", "USER"));


        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.nome()).isEqualTo("Gabriel");
        assertThat(response.email()).isEqualTo("gabriel@email.com");
        assertThat(response.ativo()).isTrue();
        assertThat(response.perfis()).contains("ADMIN", "USER");
    }
}
