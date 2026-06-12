package br.com.oficina48.application.dto;

import br.com.oficina48.domain.model.Cliente;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ClienteRequest (
        @NotBlank(message = "Nome não pode ser branco ou null")
        @Size(min = 3, max = 255, message = "Nome deve ter entre 3 e 255 caracteres")
        String nome,
        @NotBlank(message = "Documento não pode ser branco ou null")
        String documento,
        @NotNull(message = "Telefone não pode ser null")
        String telefone,
        Long usuarioId
        ) {

    public Cliente createModel() {
        return new Cliente(nome, documento, telefone, usuarioId);
    }

    @Override
    public String nome() {
        return nome;
    }

    @Override
    public String documento() {
        return documento;
    }

    @Override
    public String telefone() {
        return telefone;
    }

    @Override
    public Long usuarioId() {
        return usuarioId;
    }
}

