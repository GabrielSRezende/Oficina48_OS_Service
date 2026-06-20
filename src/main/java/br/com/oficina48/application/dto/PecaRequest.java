package br.com.oficina48.application.dto;

import br.com.oficina48.domain.model.Peca;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

public record PecaRequest (
    @NotBlank(message = "Nome não pode ser branco ou null")
    String nome,
    @NotBlank(message = "Codigo do fabricante não pode ser branco ou null")
    String codigoFabricante,
    @NotNull(message = "Preço não pode ser null")
    @DecimalMin(value = "0.0", inclusive = true, message = "Preço deve ser maior ou igual a zero")
    BigDecimal preco,
    @NotNull(message = "Quantidade Estoque não pode ser null")
    @PositiveOrZero(message = "Quantidade Estoque deve ser maior ou igual a zero")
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
