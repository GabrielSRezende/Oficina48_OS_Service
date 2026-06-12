package br.com.oficina48.application.dto;

import java.math.BigDecimal;
import java.util.List;

public record OrdemServicoRequest(Long veiculoId, List<ItemRequest> servicos, List<ItemRequest> pecas, List<ItemRequest> insumos, String observacoes) {

    public OrdemServicoInput toInput() {
        return new OrdemServicoInput(this.veiculoId,
                this.servicos.stream()
                        .map(s -> new OrdemServicoInput.ItemInput(s.id, s.quantidade)).toList(),
                this.pecas.stream()
                        .map(p -> new OrdemServicoInput.ItemInput(p.id, p.quantidade)).toList(),
                this.insumos.stream()
                        .map(i -> new OrdemServicoInput.ItemInput(i.id, i.quantidade)).toList(),
                observacoes);
    }

    @Override
    public Long veiculoId() {
        return veiculoId;
    }

    @Override
    public List<ItemRequest> servicos() {
        return servicos;
    }

    @Override
    public List<ItemRequest> pecas() {
        return pecas;
    }

    @Override
    public List<ItemRequest> insumos() {
        return insumos;
    }

    @Override
    public String observacoes() {
        return observacoes;
    }

    public record ItemRequest(Long id, BigDecimal quantidade) {
        @Override
        public Long id() {
            return id;
        }

        @Override
        public BigDecimal quantidade() {
            return quantidade;
        }
    }
}
