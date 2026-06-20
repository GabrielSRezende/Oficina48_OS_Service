package br.com.oficina48.application.usecase.usuario;

import br.com.oficina48.domain.model.Perfil;
import br.com.oficina48.domain.model.Usuario;
import br.com.oficina48.domain.repository.UsuarioRepository;
import br.com.oficina48.infrastructure.exception.BusinessException;
import br.com.oficina48.infrastructure.exception.EntityAlreadyExistsException;
import br.com.oficina48.infrastructure.exception.EntityNotFoundException;
import br.com.oficina48.application.usecase.perfil.BuscarPerfilPorIdUseCase;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Set;

public class CriarUsuarioUseCase {

    private final UsuarioRepository repository;
    private final BuscarPerfilPorIdUseCase buscarPerfilPorIdUseCase;
    private final PasswordEncoder passwordEncoder;

    public CriarUsuarioUseCase(UsuarioRepository repository, BuscarPerfilPorIdUseCase buscarPerfilPorIdUseCase, PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.buscarPerfilPorIdUseCase = buscarPerfilPorIdUseCase;
        this.passwordEncoder = passwordEncoder;
    }

    public Usuario executar(Usuario usuario, Set<Long> perfisIds) {
        if (repository.buscarPorEmail(usuario.getEmail()).isPresent()) {
            throw new EntityAlreadyExistsException("Já existe usuário com email [%s].", usuario.getEmail());
        }

        usuario.setSenha(passwordEncoder.encode(usuario.getSenha()));

        if (perfisIds == null || perfisIds.isEmpty()) {
            throw new BusinessException("Usuário deve possuir ao menos um perfil.");
        }

        perfisIds.forEach(id -> {
            Perfil perfil = this.buscarPerfilPorIdUseCase.executar(id);

            usuario.adicionarPerfil(perfil);
        });

        return this.repository.salvar(usuario);
    }
}
