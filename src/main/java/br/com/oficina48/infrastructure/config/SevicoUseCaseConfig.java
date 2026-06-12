package br.com.oficina48.infrastructure.config;

import br.com.oficina48.application.usecase.servico.*;
import br.com.oficina48.domain.repository.ServicoRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SevicoUseCaseConfig {

    @Bean
    public AtualizarServicoUseCase atualizarServicoUseCase(ServicoRepository repository, BuscarServicoPorIdUseCase buscarServicoPorIdUseCase) {
        return new AtualizarServicoUseCase(repository, buscarServicoPorIdUseCase);
    }

    @Bean
    public CriarServicoUseCase criarServicoUseCase(ServicoRepository repository) {
        return new CriarServicoUseCase(repository);
    }

    @Bean
    public ExcluirServicoUseCase excluirServicoUseCase(ServicoRepository repository, BuscarServicoPorIdUseCase buscarServicoPorIdUseCase) {
        return new ExcluirServicoUseCase(repository, buscarServicoPorIdUseCase);
    }

    @Bean
    public ListarServicoUseCase listarServicoUseCase(ServicoRepository repository) {
        return new ListarServicoUseCase(repository);
    }

    @Bean
    public BuscarServicoPorIdUseCase buscarServicoPorIdUseCase(ServicoRepository repository) {
        return new BuscarServicoPorIdUseCase(repository);
    }
}
