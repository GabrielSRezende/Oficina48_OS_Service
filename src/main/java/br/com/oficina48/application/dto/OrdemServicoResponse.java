package br.com.oficina48.application.dto;

import br.com.oficina48.domain.enums.StatusOrdemServico;
import br.com.oficina48.domain.model.OrdemServico;
import java.time.LocalDateTime;

public record OrdemServicoResponse(
        Long id,
        Long veiculoId,
        StatusOrdemServico status,
        String observacoes,
        LocalDateTime dataAbertura,
        LocalDateTime dataFechamento
) {

    public static OrdemServicoResponse fromModel(OrdemServico model) {
        return new OrdemServicoResponse(
                model.getId(),
                model.getVeiculo() != null ? model.getVeiculo().getId() : null,
                model.getStatus(),
                model.getObservacoes(),
                model.getDataAbertura(),
                model.getDataFechamento()
        );
    }

    @Override
    public Long id() {
        return id;
    }
}
