package br.com.oficina48.application.mapper;

import org.springframework.stereotype.Component;

import br.com.oficina48.domain.model.Insumo;
import br.com.oficina48.infrastructure.entity.InsumoEntity;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class InsumoMapper {
    public InsumoEntity toEntity(Insumo insumo) {
        if (insumo == null) {
            return null;
        }

        InsumoEntity entity = new InsumoEntity();

        entity.setId(insumo.getId());
        entity.setNome(insumo.getNome());
        entity.setUnidade(insumo.getUnidade());
        entity.setPrecoUnitario(insumo.getPrecoUnitario());
        entity.setQuantidadeEstoque(insumo.getQuantidadeEstoque());

        return entity;
    }

    public Insumo toModel(InsumoEntity entity) {
        if (entity == null) {
            return null;
        }

        Insumo insumo = new Insumo();

        insumo.setId(entity.getId());
        insumo.setNome(entity.getNome());
        insumo.setUnidade(entity.getUnidade());
        insumo.setPrecoUnitario(entity.getPrecoUnitario());
        insumo.setQuantidadeEstoque(entity.getQuantidadeEstoque());

        return insumo;
    }

    public List<InsumoEntity> toEntityList(List<Insumo> insumos) {
        if (insumos == null) return List.of();
        return insumos.stream()
                .map(this::toEntity)
                .collect(Collectors.toList());
    }

    public List<Insumo> toModelList(List<InsumoEntity> entities) {
        if (entities == null) return List.of();
        return entities.stream()
                .map(this::toModel)
                .collect(Collectors.toList());
    }
}
