package br.com.oficina48.application.dto;

import br.com.oficina48.domain.model.Insumo;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record InsumoRequest (
    @NotBlank(message = "Nome não pode ser branco ou null")
    String nome,
    @NotBlank(message = "Unidade não pode ser branco ou null")
    String unidade,
    @NotNull(message = "Preço unitário não pode ser null")
    BigDecimal precoUnitario,
    @NotNull(message = "Quantidade Estoque não pode ser null")
    BigDecimal quantidadeEstoque

    ) {
    public Insumo createModel() {
        return new Insumo(nome, unidade, precoUnitario, quantidadeEstoque);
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
    public BigDecimal quantidadeEstoque() {
        return quantidadeEstoque;
    }
}

