package br.com.oficina48.application.dto;

import java.math.BigDecimal;
import java.util.List;

public record OrdemServicoInput (Long veiculoId, List<ItemInput> servicos, List<ItemInput> pecas, List<ItemInput> insumos, String observacoes) {

    public record ItemInput(Long id, BigDecimal quantidade) {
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
