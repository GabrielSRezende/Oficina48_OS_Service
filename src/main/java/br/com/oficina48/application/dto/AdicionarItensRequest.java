package br.com.oficina48.application.dto;

import br.com.oficina48.domain.enums.TipoItemOrdemServico;

import java.util.List;

public record AdicionarItensRequest(
        TipoItemOrdemServico tipo,
        List<ItemQuantidadeRequest> itens
) {
    public AdicionarItensInput toInput() {
        return new AdicionarItensInput(this.tipo,
                this.itens.stream().map(
                        i -> new ItemQuantidadeInput(i.id(), i.quantidade())
                ).toList()
        );
    }
}