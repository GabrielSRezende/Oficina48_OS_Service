package br.com.oficina48.application.dto;

import br.com.oficina48.domain.model.Cliente;

import br.com.oficina48.infrastructure.util.DateUtils;

import java.time.LocalDateTime;

public record ClienteResponse ( Long id, String nome, String documento, String telefone, LocalDateTime dataCadastro, Long usuarioId){

    public static ClienteResponse fromModel(Cliente model) {
        return new ClienteResponse(model.getId(), model.getNome(), model.getDocumento(), model.getTelefone(), LocalDateTime.now(DateUtils.DEFAULT_ZONE_ID), model.getUsuario().getId());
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
    public String documento() {
        return documento;
    }

    @Override
    public String telefone() {
        return telefone;
    }

    @Override
    public LocalDateTime dataCadastro() {
        return dataCadastro;
    }

    @Override
    public Long usuarioId() {
        return usuarioId;
    }
}
