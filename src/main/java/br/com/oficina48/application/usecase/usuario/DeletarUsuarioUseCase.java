package br.com.oficina48.application.usecase.usuario;

import br.com.oficina48.domain.repository.UsuarioRepository;

public class DeletarUsuarioUseCase {

    private final UsuarioRepository repository;
    private final BuscarUsuarioPorIdUseCase buscarUsuarioPorIdUseCase;

    public DeletarUsuarioUseCase(UsuarioRepository repository, BuscarUsuarioPorIdUseCase buscarUsuarioPorIdUseCase) {
        this.repository = repository;
        this.buscarUsuarioPorIdUseCase = buscarUsuarioPorIdUseCase;
    }

    public void executar(Long id) {
        this.buscarUsuarioPorIdUseCase.executar(id);
        this.repository.deletar(id);
    }
}
