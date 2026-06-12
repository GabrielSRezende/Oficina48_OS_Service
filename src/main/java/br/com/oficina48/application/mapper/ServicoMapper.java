package br.com.oficina48.application.mapper;

import br.com.oficina48.domain.model.Servico;
import br.com.oficina48.infrastructure.entity.ServicoEntity;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class ServicoMapper {

    public ServicoEntity toEntity(Servico servico) {
        return new ServicoEntity(
                servico.getId(),
                servico.getNome(),
                servico.getDescricao(),
                servico.getPrecoBase()
        );
    }

    public Servico toModel(ServicoEntity entity) {
        return new Servico(
                entity.getId(),
                entity.getNome(),
                entity.getDescricao(),
                entity.getPrecoBase()
        );
    }

    public List<ServicoEntity> toEntityList(List<Servico> servicos) {
        if (servicos == null) return List.of();
        return servicos.stream()
                .map(this::toEntity)
                .collect(Collectors.toList());
    }

    public List<Servico> toModelList(List<ServicoEntity> entities) {
        if (entities == null) return List.of();
        return entities.stream()
                .map(this::toModel)
                .collect(Collectors.toList());
    }
}
