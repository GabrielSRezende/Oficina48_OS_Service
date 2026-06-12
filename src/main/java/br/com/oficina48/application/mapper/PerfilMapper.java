package br.com.oficina48.application.mapper;

import br.com.oficina48.domain.model.Perfil;
import br.com.oficina48.infrastructure.entity.PerfilEntity;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class PerfilMapper {

    public Perfil toModel(PerfilEntity entity) {
        if (entity == null) return null;

        return new Perfil(
                entity.getId(),
                entity.getNome()
        );
    }

    public PerfilEntity toEntity(Perfil perfil) {
        if (perfil == null) return null;

        PerfilEntity entity = new PerfilEntity();
        entity.setId(perfil.getId());
        entity.setNome(perfil.getNome());
        return entity;
    }

    public Set<Perfil> toModelSet(Set<PerfilEntity> entities) {
        if (entities == null) return new HashSet<>();

        return entities.stream()
                .map(this::toModel)
                .collect(Collectors.toSet());
    }

    public Set<PerfilEntity> toEntitySet(Set<Perfil> perfis) {
        if (perfis == null) return new HashSet<>();

        return perfis.stream()
                .map(this::toEntity)
                .collect(Collectors.toSet());
    }
}
