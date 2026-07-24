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
        assertNull(mapper.toModel(null));

        PerfilEntity entity = new PerfilEntity();
        entity.setId(1L);
        entity.setNome("ADMIN");

        Perfil model = mapper.toModel(entity);
        assertNotNull(model);
        assertEquals(1L, model.getId());
        assertEquals("ADMIN", model.getNome());
    }

    @Test
    void deveMapearModelParaEntity() {
        assertNull(mapper.toEntity(null));

        Perfil model = new Perfil(1L, "ADMIN");

        PerfilEntity entity = mapper.toEntity(model);
        assertNotNull(entity);
        assertEquals(1L, entity.getId());
        assertEquals("ADMIN", entity.getNome());
    }

    @Test
    void deveMapearSets() {
        assertTrue(mapper.toModelSet(null).isEmpty());
        assertTrue(mapper.toEntitySet(null).isEmpty());

        PerfilEntity entity = new PerfilEntity();
        entity.setId(1L);
        entity.setNome("ADMIN");

        Set<Perfil> modelSet = mapper.toModelSet(Set.of(entity));
        assertEquals(1, modelSet.size());

        Set<PerfilEntity> entitySet = mapper.toEntitySet(modelSet);
        assertEquals(1, entitySet.size());
    }
}
