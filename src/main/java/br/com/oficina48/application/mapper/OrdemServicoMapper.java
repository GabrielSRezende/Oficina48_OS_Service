package br.com.oficina48.application.mapper;

import br.com.oficina48.application.dto.ItemResponse;
import br.com.oficina48.application.dto.OrdemServicoResponse;
import br.com.oficina48.domain.model.*;
import br.com.oficina48.infrastructure.entity.*;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class OrdemServicoMapper {

    private final VeiculoMapper veiculoMapper;
    private final ServicoMapper servicoMapper;
    private final PecaMapper pecaMapper;
    private final InsumoMapper insumoMapper;

    public OrdemServicoMapper(VeiculoMapper veiculoMapper,
                              ServicoMapper servicoMapper,
                              PecaMapper pecaMapper,
                              InsumoMapper insumoMapper) {
        this.veiculoMapper = veiculoMapper;
        this.servicoMapper = servicoMapper;
        this.pecaMapper = pecaMapper;
        this.insumoMapper = insumoMapper;
    }

    public OrdemServicoEntity toEntity(OrdemServico ordem) {
        if (ordem == null) return null;

        OrdemServicoEntity entity = new OrdemServicoEntity();
        entity.setId(ordem.getId());
        entity.setVeiculo(veiculoMapper.toEntity(ordem.getVeiculo()));
        entity.setStatus(ordem.getStatus());
        entity.setObservacoes(ordem.getObservacoes());
        entity.setSagaId(ordem.getSagaId());
        entity.setSagaStatus(ordem.getSagaStatus());
        entity.setUltimoEventoSagaIdProcessado(ordem.getUltimoEventoSagaIdProcessado());
        entity.setMotivoFalhaSaga(ordem.getMotivoFalhaSaga());
        entity.setDataAbertura(ordem.getDataAbertura());
        entity.setDataFechamento(ordem.getDataFechamento());
        entity.setDataUltimaAlteracao(ordem.getDataUltimaAlteracao());
        entity.setValorOrcamento(ordem.calcularOrcamento());

        ordem.getItensServico().forEach(item -> {
            ItemServicoEntity entityItem = new ItemServicoEntity();
            entityItem.setOrdemServico(entity);
            entityItem.setServico(servicoMapper.toEntity(item.getServico()));
            entityItem.setQuantidade(item.getQuantidade());
            entityItem.setValorUnitario(item.getValorUnitario());
            entity.getItensServico().add(entityItem);
        });

        ordem.getItensPeca().forEach(item -> {
            ItemPecaEntity entityItem = new ItemPecaEntity();
            entityItem.setOrdemServico(entity);
            entityItem.setPeca(pecaMapper.toEntity(item.getPeca()));
            entityItem.setQuantidade(item.getQuantidade());
            entityItem.setValorUnitario(item.getValorUnitario());
            entity.getItensPeca().add(entityItem);
        });

        ordem.getItensInsumo().forEach(item -> {
            ItemInsumoEntity entityItem = new ItemInsumoEntity();
            entityItem.setOrdemServico(entity);
            entityItem.setInsumo(insumoMapper.toEntity(item.getInsumo()));
            entityItem.setQuantidade(item.getQuantidade());
            entityItem.setValorUnitario(item.getValorUnitario());
            entity.getItensInsumo().add(entityItem);
        });

        return entity;
    }

    public OrdemServico toModel(OrdemServicoEntity entity) {
        if (entity == null) return null;

        OrdemServico ordem = new OrdemServico();
        ordem.setId(entity.getId());
        ordem.setVeiculo(veiculoMapper.toModel(entity.getVeiculo()));
        ordem.setStatus(entity.getStatus());
        ordem.setObservacoes(entity.getObservacoes());
        ordem.setSagaId(entity.getSagaId());
        ordem.setSagaStatus(entity.getSagaStatus());
        ordem.setUltimoEventoSagaIdProcessado(entity.getUltimoEventoSagaIdProcessado());
        ordem.setMotivoFalhaSaga(entity.getMotivoFalhaSaga());
        ordem.setDataAbertura(entity.getDataAbertura());
        ordem.setDataFechamento(entity.getDataFechamento());
        ordem.setDataUltimaAlteracao(entity.getDataUltimaAlteracao());

        ordem.setItensServico(
                entity.getItensServico().stream().map(item -> new ItemServico(
                        servicoMapper.toModel(item.getServico()),
                        item.getQuantidade(),
                        item.getValorUnitario()
                )).collect(Collectors.toList())
        );

        ordem.setItensPeca(
                entity.getItensPeca().stream().map(item -> new ItemPeca(
                        pecaMapper.toModel(item.getPeca()),
                        item.getQuantidade(),
                        item.getValorUnitario()
                )).collect(Collectors.toList())
        );

        ordem.setItensInsumo(
                entity.getItensInsumo().stream().map(item -> new ItemInsumo(
                        insumoMapper.toModel(item.getInsumo()),
                        item.getQuantidade(),
                        item.getValorUnitario()
                )).collect(Collectors.toList())
        );

        return ordem;
    }

    public OrdemServicoResponse toResponse(OrdemServico ordem) {
        return new OrdemServicoResponse(
                ordem.getId(),
                ordem.getVeiculo() != null ? ordem.getVeiculo().getId() : null,
                ordem.getStatus(),
                ordem.calcularOrcamento(),
                ordem.getObservacoes(),
                ordem.getDataAbertura(),
                ordem.getDataFechamento(),
                ordem.getItensServico() == null ? List.of() :
                        ordem.getItensServico().stream()
                                .map(i -> new ItemResponse(
                                        i.getServico().getNome(),
                                        i.getQuantidade()
                                ))
                                .collect(Collectors.toList()),
                ordem.getItensPeca() == null ? List.of() :
                        ordem.getItensPeca().stream()
                                .map(i -> new ItemResponse(
                                        i.getPeca().getNome(),
                                        i.getQuantidade()
                                ))
                                .collect(Collectors.toList()),
                ordem.getItensInsumo() == null ? List.of() :
                        ordem.getItensInsumo().stream()
                                .map(i -> new ItemResponse(
                                        i.getInsumo().getNome(),
                                        i.getQuantidade().doubleValue()
                                ))
                                .collect(Collectors.toList())
        );
    }
}
