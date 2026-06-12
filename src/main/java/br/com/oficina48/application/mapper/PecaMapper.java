package br.com.oficina48.application.mapper;

import org.springframework.stereotype.Component;

import br.com.oficina48.domain.model.Peca;
import br.com.oficina48.infrastructure.entity.PecaEntity;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class PecaMapper {
    public PecaEntity toEntity(Peca peca) {
        if (peca == null) {
            return null;
        }

        PecaEntity entity = new PecaEntity();

        entity.setId(peca.getId());
        entity.setNome(peca.getNome());
        entity.setCodigoFabricante(peca.getCodigoFabricante());
        entity.setPreco(peca.getPreco());
        entity.setQuantidadeEstoque(peca.getQuantidadeEstoque());

        return entity;
    }

    public Peca toModel(PecaEntity entity) {
        if (entity == null) {
            return null;
        }

        Peca peca = new Peca();

        peca.setId(entity.getId());
        peca.setNome(entity.getNome());
        peca.setCodigoFabricante(entity.getCodigoFabricante());
        peca.setPreco(entity.getPreco());
        peca.setQuantidadeEstoque(entity.getQuantidadeEstoque());

        return peca;
    }

    public List<PecaEntity> toEntityList(List<Peca> pecas) {
        if (pecas == null) return List.of();
        return pecas.stream()
                .map(this::toEntity)
                .collect(Collectors.toList());
    }

    public List<Peca> toModelList(List<PecaEntity> entities) {
        if (entities == null) return List.of();
        return entities.stream()
                .map(this::toModel)
                .collect(Collectors.toList());
    }
}
