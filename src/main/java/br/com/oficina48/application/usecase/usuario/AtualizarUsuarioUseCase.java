package br.com.oficina48.application.usecase.usuario;

import br.com.oficina48.domain.model.Perfil;
import br.com.oficina48.domain.model.Usuario;
import br.com.oficina48.domain.repository.UsuarioRepository;
import br.com.oficina48.infrastructure.exception.BusinessException;
import br.com.oficina48.infrastructure.exception.EntityAlreadyExistsException;
import br.com.oficina48.infrastructure.exception.EntityNotFoundException;
import br.com.oficina48.application.usecase.perfil.BuscarPerfilPorIdUseCase;

import java.util.Set;

public class AtualizarUsuarioUseCase {

    private final UsuarioRepository repository;
    private final BuscarUsuarioPorIdUseCase buscarUsuarioPorIdUseCase;
    private final BuscarPerfilPorIdUseCase buscarPerfilPorIdUseCase;

    public AtualizarUsuarioUseCase(UsuarioRepository repository, BuscarUsuarioPorIdUseCase buscarUsuarioPorIdUseCase, BuscarPerfilPorIdUseCase buscarPerfilPorIdUseCase) {
        this.repository = repository;
        this.buscarUsuarioPorIdUseCase = buscarUsuarioPorIdUseCase;
        this.buscarPerfilPorIdUseCase = buscarPerfilPorIdUseCase;
    }

    public Usuario executar(Long id, Usuario usuario, Set<Long> perfisIds) {
        Usuario usuarioEncontrado = this.buscarUsuarioPorIdUseCase.executar(id);

        repository.buscarPorEmail(usuario.getEmail())
                .filter(existente -> !existente.getId().equals(id))
                .ifPresent(existente -> {
                    throw new EntityAlreadyExistsException("Já existe usuário com email [%s].", usuario.getEmail());
                });

        usuarioEncontrado.atualizarDados(usuario.getNome(), usuario.getEmail());

        if (perfisIds == null || perfisIds.isEmpty()) {
            throw new BusinessException("Usuário deve possuir ao menos um perfil.");
        }

        usuarioEncontrado.getPerfis().clear();

        perfisIds.forEach(idPerfil -> {
            Perfil perfil = this.buscarPerfilPorIdUseCase.executar(idPerfil);
            usuarioEncontrado.adicionarPerfil(perfil);
        });

        return this.repository.salvar(usuarioEncontrado);
    }
}
