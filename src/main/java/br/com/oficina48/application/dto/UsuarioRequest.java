package br.com.oficina48.application.dto;

import br.com.oficina48.domain.model.Usuario;
import jakarta.validation.constraints.NotBlank;

import java.util.Set;

public record UsuarioRequest (
        @NotBlank(message = "Nome não pode ser branco ou null")
        String nome,
        @NotBlank(message = "E-mail não pode ser branco ou null")
        String email,
        @NotBlank(message = "Senha não pode ser branco ou null")
        String senha,
        Set<Long> perfis
        )
        {

            public Usuario createModel() {
                return new Usuario(nome, email, senha);
            }

            @Override
            public String email() {
                return email;
            }

            @Override
            public String senha() {
                return senha;
            }

            @Override
            public String nome() {
                return nome;
            }
}

