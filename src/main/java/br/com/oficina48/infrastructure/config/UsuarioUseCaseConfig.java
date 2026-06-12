package br.com.oficina48.infrastructure.config;

import br.com.oficina48.application.usecase.usuario.*;
import br.com.oficina48.domain.repository.UsuarioRepository;
import br.com.oficina48.application.usecase.perfil.BuscarPerfilPorIdUseCase;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class UsuarioUseCaseConfig {

    @Bean
    public CriarUsuarioUseCase criarUsuarioUseCase(UsuarioRepository repository, BuscarPerfilPorIdUseCase buscarPerfilPorIdUseCase, PasswordEncoder passwordEncoder) {
        return new CriarUsuarioUseCase(repository, buscarPerfilPorIdUseCase, passwordEncoder);
    }

    @Bean
    public ListarUsuariosUseCase listarUsuariosUseCase(UsuarioRepository repository) {
        return new ListarUsuariosUseCase(repository);
    }

    @Bean
    public AtualizarUsuarioUseCase atualizarUsuarioUseCase(UsuarioRepository repository, BuscarUsuarioPorIdUseCase buscarUsuarioPorIdUseCase, BuscarPerfilPorIdUseCase buscarPerfilPorIdUseCase) {
        return new AtualizarUsuarioUseCase(repository, buscarUsuarioPorIdUseCase, buscarPerfilPorIdUseCase);
    }

    @Bean
    public BuscarUsuarioPorIdUseCase buscarUsuarioPorIdUseCase(UsuarioRepository repository) {
        return new BuscarUsuarioPorIdUseCase(repository);
    }

    @Bean
    public BuscarUsuarioPorEmailUseCase buscarUsuarioPorEmailUseCase(UsuarioRepository repository) {
        return new BuscarUsuarioPorEmailUseCase(repository);
    }

    @Bean
    public DeletarUsuarioUseCase DeletarUsuarioUseCase(UsuarioRepository repository, BuscarUsuarioPorIdUseCase buscarUsuarioPorIdUseCase) {
        return new DeletarUsuarioUseCase(repository, buscarUsuarioPorIdUseCase);
    }
}
