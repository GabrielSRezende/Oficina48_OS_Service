package br.com.oficina48.application.usecase.usuario;

import br.com.oficina48.domain.model.Usuario;
import br.com.oficina48.domain.repository.UsuarioRepository;

import java.util.List;

public class ListarUsuariosUseCase {

    private final UsuarioRepository repository;

    public ListarUsuariosUseCase(UsuarioRepository repository) {
        this.repository = repository;
    }

    public List<Usuario> executar() {
        return this.repository.listarTodos();
    }
}
