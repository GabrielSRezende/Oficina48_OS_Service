package br.com.oficina48.application.dto;

public record LoginRequest (String email, String senha) {

    @Override
    public String email() {
        return email;
    }

    @Override
    public String senha() {
        return senha;
    }
}
