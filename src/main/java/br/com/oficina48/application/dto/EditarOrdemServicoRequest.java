package br.com.oficina48.application.dto;

import java.math.BigDecimal;
import java.util.List;

public record EditarOrdemServicoRequest(
        Long veiculoId,
        String observacoes,
        List<ItemRequest> servicos,
        List<ItemRequest> pecas,
        List<ItemRequest> insumos
) {

    public record ItemRequest(
            Long id,
            BigDecimal quantidade
    ) {}

    public EditarOrdemServicoInput toInput() {
        return new EditarOrdemServicoInput(
                this.veiculoId,
                this.observacoes,
                this.servicos.stream().map(
                        s -> new EditarOrdemServicoInput.ItemInput(s.id(), s.quantidade())
                ).toList(),
                this.pecas.stream().map(
                        p -> new EditarOrdemServicoInput.ItemInput(p.id(), p.quantidade())
                ).toList(),
                this.insumos.stream().map(
                        i -> new EditarOrdemServicoInput.ItemInput(i.id(), i.quantidade())
                ).toList()

        );
    }
}
