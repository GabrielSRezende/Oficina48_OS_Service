package br.com.oficina48.application.usecase.usuario;

import br.com.oficina48.domain.model.Usuario;
import br.com.oficina48.domain.repository.UsuarioRepository;
import br.com.oficina48.infrastructure.exception.EntityNotFoundException;

public class BuscarUsuarioPorEmailUseCase {

    private final UsuarioRepository repository;

    public BuscarUsuarioPorEmailUseCase(UsuarioRepository repository) {
        this.repository = repository;
    }

    public Usuario executar(String email) {
        return this.repository.buscarPorEmail(email)
                .orElseThrow(() -> new EntityNotFoundException("Usuário com email [%s] não encontrado", email));
    }
}
