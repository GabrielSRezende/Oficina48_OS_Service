package br.com.oficina48.infrastructure.config;

import br.com.oficina48.application.usecase.insumo.*;
import br.com.oficina48.domain.repository.InsumoRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class InsumoUseCaseConfig {

    @Bean
    public AtualizarInsumoUseCase atualizarInsumoUseCase(InsumoRepository repository, BuscarInsumoPorIdUseCase buscarInsumoPorIdUseCase) {
        return new AtualizarInsumoUseCase(repository, buscarInsumoPorIdUseCase);
    }

    @Bean
    public BuscarInsumoPorIdUseCase buscarInsumoPorIdUseCase(InsumoRepository repository) {
        return new BuscarInsumoPorIdUseCase(repository);
    }

    @Bean
    public CriarInsumoUseCase criarInsumoUseCase(InsumoRepository repository) {
        return new CriarInsumoUseCase(repository);
    }

    @Bean
    public DeletarInsumoUseCase deletarInsumoUseCase(InsumoRepository repository, BuscarInsumoPorIdUseCase buscarInsumoPorIdUseCase) {
        return new DeletarInsumoUseCase(repository, buscarInsumoPorIdUseCase);
    }

    @Bean
    public ListarInsumosUseCase listarInsumosUseCase(InsumoRepository repository) {
        return new ListarInsumosUseCase(repository);
    }
}


