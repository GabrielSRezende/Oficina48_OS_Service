package br.com.oficina48.infrastructure.config;

import br.com.oficina48.application.usecase.peca.*;
import br.com.oficina48.domain.repository.PecaRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class PecaUseCaseConfig {

    @Bean
    public AtualizarPecaUseCase atualizarPecaUseCase(PecaRepository repository, BuscarPecaPorIdUseCase buscarPecaPorIdUseCase) {
        return new AtualizarPecaUseCase(repository, buscarPecaPorIdUseCase);
    }

    @Bean
    public BuscarPecaPorIdUseCase buscarPecaPorIdUseCase(PecaRepository repository) {
        return new BuscarPecaPorIdUseCase(repository);
    }

    @Bean
    public CriarPecaUseCase criarPecaUseCase(PecaRepository repository) {
        return new CriarPecaUseCase(repository);
    }

    @Bean
    public DeletarPecaUseCase deletarPecaUseCase(PecaRepository repository, BuscarPecaPorIdUseCase buscarPecaPorIdUseCase) {
        return new DeletarPecaUseCase(repository, buscarPecaPorIdUseCase);
    }

    @Bean
    public ListarPecasUseCase listarPecasUseCase(PecaRepository repository) {
        return new ListarPecasUseCase(repository);
    }
}
