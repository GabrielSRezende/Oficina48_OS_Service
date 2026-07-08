package br.com.oficina48.application.mapper;

import br.com.oficina48.application.dto.OrdemServicoResponse;
import br.com.oficina48.domain.model.OrdemServico;
import br.com.oficina48.infrastructure.entity.OrdemServicoEntity;
import org.springframework.stereotype.Component;

@Component
public class OrdemServicoMapper {

    private final VeiculoMapper veiculoMapper;

    public OrdemServicoMapper(VeiculoMapper veiculoMapper) {
        this.veiculoMapper = veiculoMapper;
    }

    public OrdemServicoEntity toEntity(OrdemServico ordem) {
        if (ordem == null) {
            return null;
        }

        OrdemServicoEntity entity = new OrdemServicoEntity();
        entity.setId(ordem.getId());
        entity.setVeiculo(veiculoMapper.toEntity(ordem.getVeiculo()));
        entity.setStatus(ordem.getStatus());
        entity.setObservacoes(ordem.getObservacoes());
        entity.setSagaId(ordem.getSagaId());
        entity.setMotivoErro(ordem.getMotivoErro());
        entity.setDataAbertura(ordem.getDataAbertura());
        entity.setDataFechamento(ordem.getDataFechamento());
        entity.setDataUltimaAlteracao(ordem.getDataUltimaAlteracao());
        entity.setDeletedAt(ordem.getDeletedAt());
        entity.setValorOrcamento(ordem.getValorOrcamento());
        return entity;
    }

    public OrdemServico toModel(OrdemServicoEntity entity) {
        if (entity == null) {
            return null;
        }

        OrdemServico ordem = new OrdemServico();
        ordem.setId(entity.getId());
        ordem.setVeiculo(veiculoMapper.toModel(entity.getVeiculo()));
        ordem.setStatus(entity.getStatus());
        ordem.setObservacoes(entity.getObservacoes());
        ordem.setSagaId(entity.getSagaId());
        ordem.setMotivoErro(entity.getMotivoErro());
        ordem.setDataAbertura(entity.getDataAbertura());
        ordem.setDataFechamento(entity.getDataFechamento());
        ordem.setDataUltimaAlteracao(entity.getDataUltimaAlteracao());
        ordem.setDeletedAt(entity.getDeletedAt());
        ordem.setValorOrcamento(entity.getValorOrcamento());
        return ordem;
    }

    public OrdemServicoResponse toResponse(OrdemServico ordem) {
        return OrdemServicoResponse.fromModel(ordem);
    }
}
