package br.com.oficina48.application.dto;

import br.com.oficina48.domain.model.Peca;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record PecaRequest (
    @NotBlank(message = "Nome não pode ser branco ou null")
    String nome,
    @NotBlank(message = "Codigo do fabricante não pode ser branco ou null")
    String codigoFabricante,
    @NotNull(message = "Preço não pode ser null")
    BigDecimal preco,
    @NotNull(message = "Quantidade Estoque não pode ser null")
    Integer quantidadeEstoque
    ) {
    public Peca createModel() {
        return new Peca(nome, codigoFabricante, preco, quantidadeEstoque);
    }

    @Override
    public String nome() {
        return nome;
    }

    @Override
    public String codigoFabricante() {
        return codigoFabricante;
    }

    @Override
    public BigDecimal preco() {
        return preco;
    }

    @Override
    public Integer quantidadeEstoque() {
        return quantidadeEstoque;
    }
}

