package br.com.oficina48.application.mapper;

import br.com.oficina48.domain.model.Perfil;
import br.com.oficina48.infrastructure.entity.PerfilEntity;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class PerfilMapperTest {

    private final PerfilMapper mapper = new PerfilMapper();

    @Test
    void deveMapearEntityParaModel() {
        PerfilEntity entity = new PerfilEntity(1L, "ADMIN");

        Perfil perfil = mapper.toModel(entity);

        assertEquals(1L, perfil.getId());
        assertEquals("ADMIN", perfil.getNome());
    }

    @Test
    void deveMapearSet() {
        Set<PerfilEntity> entities = Set.of(new PerfilEntity(1L, "USER"));

        Set<Perfil> perfis = mapper.toModelSet(entities);

        assertEquals(1, perfis.size());
        assertEquals("USER", perfis.iterator().next().getNome());
    }
}
