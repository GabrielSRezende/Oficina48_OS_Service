package br.com.oficina48.application.dto;

import br.com.oficina48.domain.model.Insumo;
import java.math.BigDecimal;

public record InsumoResponse (Long id, String nome, String unidade, BigDecimal precoUnitario, BigDecimal quantidadeEstoque)
    {
        public static InsumoResponse fromModel(Insumo model) {
            return new InsumoResponse(model.getId(), model.getNome(), model.getUnidade(), model.getPrecoUnitario(), model.getQuantidadeEstoque());
        }

        @Override
        public Long id() {
            return id;
        }

        @Override
        public String nome() {
            return nome;
        }

        @Override
        public String unidade() {
            return unidade;
        }

        @Override
        public BigDecimal precoUnitario() {
            return precoUnitario;
        }

        @Override
        public BigDecimal quantidadeEstoque() { return quantidadeEstoque; }
}

