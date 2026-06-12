package br.com.oficina48.application.usecase.usuario;

import br.com.oficina48.domain.model.Usuario;
import br.com.oficina48.domain.repository.UsuarioRepository;
import br.com.oficina48.infrastructure.exception.EntityNotFoundException;

public class BuscarUsuarioPorIdUseCase {

    private final UsuarioRepository repository;

    public BuscarUsuarioPorIdUseCase(UsuarioRepository repository) {
        this.repository = repository;
    }

    public Usuario executar(Long id) {
        return this.repository.buscarPorId(id)
                .orElseThrow(() -> new EntityNotFoundException("Usuário com id [%s] não encontrado", id));
    }
}
