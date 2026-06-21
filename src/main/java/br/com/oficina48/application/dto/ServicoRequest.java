package br.com.oficina48.application.dto;

import br.com.oficina48.domain.model.Servico;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record ServicoRequest (
        @NotBlank(message = "Nome não pode ser branco ou null")
        @Size(min = 3, max = 255, message = "Nome deve ter entre 3 e 255 caracteres")
        String nome,
        @NotBlank(message = "Descrição não pode ser branco ou null")
        @Size(min = 3, max = 255, message = "Descrição deve ter entre 3 e 255 caracteres")
        String descricao,
        @NotNull(message = "Preço base não pode ser null")
        @DecimalMin(value = "0.0", inclusive = true, message = "Preço base deve ser maior ou igual a zero")
        BigDecimal precoBase
) {

    public Servico createModel() {
        return new Servico(nome, descricao, precoBase);
    }

    @Override
    public String nome() {
        return nome;
    }

    @Override
    public String descricao() {
        return descricao;
    }

    @Override
    public BigDecimal precoBase() {
        return precoBase;
    }
}
