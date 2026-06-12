package br.com.oficina48.application.dto;

import br.com.oficina48.domain.model.Perfil;
import br.com.oficina48.domain.model.Usuario;

import java.util.Set;
import java.util.stream.Collectors;

public record UsuarioResponse (
        Long id, String nome, String email, boolean ativo, Set<String> perfis
    )
    {
    public static UsuarioResponse fromModel(Usuario usuario) {
        return new UsuarioResponse(usuario.getId(), usuario.getNome(), usuario.getEmail(),true, usuario.getPerfis().stream().map(Perfil::getNome).collect(Collectors.toSet()));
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
    public String email() {
        return email;
    }

    @Override
    public boolean ativo() {
        return ativo;
    }

    @Override
    public Set<String> perfis() {
        return perfis;
    }

}

