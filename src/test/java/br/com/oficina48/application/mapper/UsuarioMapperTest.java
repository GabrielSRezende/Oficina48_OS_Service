package br.com.oficina48.application.mapper;

import br.com.oficina48.domain.model.Perfil;
import br.com.oficina48.domain.model.Usuario;
import br.com.oficina48.infrastructure.entity.UsuarioEntity;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class UsuarioMapperTest {

    private final UsuarioMapper mapper = new UsuarioMapper();

    @Test
    void deveMapearUsuarioParaEntity() {
        Perfil perfil = new Perfil(1L, "ADMIN");

        Usuario usuario = new Usuario(
                10L,
                "Gabriel",
                "gabriel@email.com",
                "123456",
                true,
                Set.of(perfil),
                LocalDateTime.now()
        );

        UsuarioEntity entity = mapper.toEntity(usuario);

        assertEquals(usuario.getId(), entity.getId());
        assertEquals(usuario.getNome(), entity.getNome());
        assertEquals(usuario.getEmail(), entity.getEmail());
        assertEquals(usuario.getSenha(), entity.getSenha());
        assertEquals(usuario.isAtivo(), entity.isAtivo());
        assertEquals(1, entity.getPerfis().size());
        assertEquals("ADMIN", entity.getPerfis().iterator().next().getNome());
    }

    @Test
    void deveMapearEntityParaUsuario() {
        UsuarioEntity entity = new UsuarioEntity();
        entity.setId(5L);
        entity.setNome("Maria");
        entity.setEmail("maria@email.com");
        entity.setSenha("senha");
        entity.setAtivo(true);
        entity.setCriadoEm(LocalDateTime.now());
        entity.setPerfis(Set.of(
                new br.com.oficina48.infrastructure.entity.PerfilEntity(2L, "USER")
        ));

        Usuario usuario = mapper.toModel(entity);

        assertEquals(entity.getId(), usuario.getId());
        assertEquals(entity.getNome(), usuario.getNome());
        assertEquals(entity.getEmail(), usuario.getEmail());
        assertEquals(entity.isAtivo(), usuario.isAtivo());
        assertEquals(1, usuario.getPerfis().size());
        assertEquals("USER", usuario.getPerfis().iterator().next().getNome());
    }
}
