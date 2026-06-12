package br.com.oficina48.application.dto;

import br.com.oficina48.domain.enums.StatusOrdemServico;
import br.com.oficina48.domain.model.OrdemServico;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrdemServicoResponse(
        Long id,
        Long veiculoId,
        StatusOrdemServico status,
        BigDecimal valorOrcamento,
        String observacoes,
        LocalDateTime dataAbertura,
        LocalDateTime dataFechamento,
        List<ItemResponse> servicos,
        List<ItemResponse> pecas,
        List<ItemResponse> insumos
) {

    public static OrdemServicoResponse fromModel(OrdemServico model) {
        return new OrdemServicoResponse(
                model.getId(),
                model.getVeiculo() != null ? model.getVeiculo().getId() : null,
                model.getStatus(),
                model.calcularOrcamento(),
                model.getObservacoes(),
                model.getDataAbertura(),
                model.getDataFechamento(),
                model.getItensServico() == null ? List.of()
                        : model.getItensServico().stream()
                        .map(item -> new ItemResponse(
                                item.getServico().getNome(),
                                item.getQuantidade()
                        ))
                        .toList(),
                model.getItensPeca() == null ? List.of()
                        : model.getItensPeca().stream()
                        .map(item -> new ItemResponse(
                                item.getPeca().getNome(),
                                item.getQuantidade()
                        ))
                        .toList(),
                model.getItensInsumo() == null ? List.of()
                        : model.getItensInsumo().stream()
                        .map(item -> new ItemResponse(
                                item.getInsumo().getNome(),
                                item.getQuantidade().doubleValue()
                        ))
                        .toList()
        );
    }

    @Override
    public Long id() {
        return id;
    }
}
