package br.com.oficina48.application.usecase.insumo;

import br.com.oficina48.domain.model.Insumo;
import br.com.oficina48.domain.repository.InsumoRepository;
import br.com.oficina48.infrastructure.exception.EntityNotFoundException;

public class BuscarInsumoPorIdUseCase {

    private final InsumoRepository repository;

    public BuscarInsumoPorIdUseCase(InsumoRepository repository) {
        this.repository = repository;
    }

    public Insumo executar(Long id) {
        return repository.buscarPorId(id)
                .orElseThrow(() -> new EntityNotFoundException("Insumo com id [%s] não encontrado", id));    }
}
