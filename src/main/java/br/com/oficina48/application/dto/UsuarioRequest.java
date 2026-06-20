package br.com.oficina48.application.dto;

import br.com.oficina48.domain.model.Usuario;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.Set;

public record UsuarioRequest (
        @NotBlank(message = "Nome não pode ser branco ou null")
        String nome,
        @NotBlank(message = "E-mail não pode ser branco ou null")
        @Email(message = "E-mail deve ser válido")
        String email,
        @NotBlank(message = "Senha não pode ser branco ou null")
        @Size(min = 8, message = "Senha deve ter ao menos 8 caracteres")
        String senha,
        @NotEmpty(message = "Usuário deve possuir ao menos um perfil.")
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
