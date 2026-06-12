package br.com.oficina48.application.usecase.perfil;

import br.com.oficina48.domain.model.Perfil;
import br.com.oficina48.domain.repository.PerfilRepository;
import br.com.oficina48.infrastructure.exception.EntityNotFoundException;

public class BuscarPerfilPorIdUseCase {

    private final PerfilRepository repository;

    public BuscarPerfilPorIdUseCase(PerfilRepository repository) {
        this.repository = repository;
    }

    public Perfil executar(Long id) {
        return this.repository.buscarPorId(id)
                .orElseThrow(() -> new EntityNotFoundException("Perfil com id [%s] não encontrado.", id));
    }
}
