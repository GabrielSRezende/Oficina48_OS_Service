package br.com.oficina48.application.dto;

import br.com.oficina48.domain.enums.TipoItemOrdemServico;

import java.util.List;

public record AdicionarItensInput(
        TipoItemOrdemServico tipo,
        List<ItemQuantidadeInput> itens
) {
}

