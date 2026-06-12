package br.com.oficina48.infrastructure.config;

import br.com.oficina48.application.usecase.veiculo.*;
import br.com.oficina48.domain.repository.VeiculoRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class VeiculoUseCaseConfig {

    @Bean
    public CriarVeiculoUseCase criarVeiculoUseCase(VeiculoRepository repository) {
        return new CriarVeiculoUseCase(repository);
    }

    @Bean
    public ListarVeiculosUseCase listarVeiculosUseCase(VeiculoRepository repository) {
        return new ListarVeiculosUseCase(repository);
    }

    @Bean
    public BuscarVeiculoPorIdUseCase buscarVeiculoPorIdUseCase(VeiculoRepository repository) {
        return new BuscarVeiculoPorIdUseCase(repository);
    }

    @Bean
    public BuscarVeiculoPorClienteUseCase buscarVeiculoPorClienteUseCase(VeiculoRepository repository) {
        return new BuscarVeiculoPorClienteUseCase(repository);
    }

    @Bean
    public AtualizarVeiculoUseCase atualizarVeiculoUseCase(VeiculoRepository repository, BuscarVeiculoPorIdUseCase buscarVeiculoPorIdUseCase) {
        return new AtualizarVeiculoUseCase(repository, buscarVeiculoPorIdUseCase);
    }

    @Bean
    public DeletarVeiculoUseCase deletarVeiculoUseCase(VeiculoRepository repository, BuscarVeiculoPorIdUseCase buscarVeiculoPorIdUseCase) {
        return new DeletarVeiculoUseCase(repository, buscarVeiculoPorIdUseCase);
    }
}
