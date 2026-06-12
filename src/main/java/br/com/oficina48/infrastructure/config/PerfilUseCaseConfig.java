package br.com.oficina48.infrastructure.config;

import br.com.oficina48.domain.repository.PerfilRepository;
import br.com.oficina48.application.usecase.perfil.BuscarPerfilPorIdUseCase;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class PerfilUseCaseConfig {

    @Bean
    public BuscarPerfilPorIdUseCase buscarPerfilPorIdUseCase(PerfilRepository repository) {
        return new BuscarPerfilPorIdUseCase(repository);
    }
}
