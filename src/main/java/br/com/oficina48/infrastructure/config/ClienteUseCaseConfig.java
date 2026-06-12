package br.com.oficina48.infrastructure.config;

import br.com.oficina48.application.usecase.cliente.*;
import br.com.oficina48.domain.repository.ClienteRepository;
import br.com.oficina48.domain.repository.UsuarioRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ClienteUseCaseConfig {

    @Bean
    public AtualizarClienteUseCase atualizarClienteUseCase(ClienteRepository repository, UsuarioRepository usuarioRepository, BuscarClientePorIdUseCase buscarClientePorIdUseCase, ValidarClientesComMesmoUsuarioUseCase validarClientesComMesmoUsuarioUseCase) {
        return new AtualizarClienteUseCase(repository, usuarioRepository, buscarClientePorIdUseCase, validarClientesComMesmoUsuarioUseCase);
    }

    @Bean
    public BuscarClientePorDocumentoUseCase buscarClientePorDocumentoUseCase(ClienteRepository repository) {
        return new BuscarClientePorDocumentoUseCase(repository);
    }

    @Bean
    public BuscarClientePorIdUseCase buscarClientePorIdUseCase(ClienteRepository repository) {
        return new BuscarClientePorIdUseCase(repository);
    }

    @Bean
    public CriarClienteUseCase criarClienteUseCase(ClienteRepository repository, UsuarioRepository usuarioRepository, ValidarClientesComMesmoUsuarioUseCase validarClientesComMesmoUsuarioUseCase) {
        return new CriarClienteUseCase(repository, usuarioRepository, validarClientesComMesmoUsuarioUseCase);
    }

    @Bean
    public DeletarClienteUseCase deletarClienteUseCase(ClienteRepository repository, BuscarClientePorIdUseCase buscarClientePorIdUseCase) {
        return new DeletarClienteUseCase(repository, buscarClientePorIdUseCase);
    }

    @Bean
    public ListarClientesUseCase listarClientesUseCase(ClienteRepository repository) {
        return new ListarClientesUseCase(repository);
    }

    @Bean
    public ValidarClientesComMesmoUsuarioUseCase validarClientesComMesmoUsuarioUseCase(ClienteRepository repository) {
        return new ValidarClientesComMesmoUsuarioUseCase(repository);
    }
}
