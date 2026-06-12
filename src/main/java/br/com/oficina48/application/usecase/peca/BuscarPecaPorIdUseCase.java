package br.com.oficina48.application.usecase.peca;

import br.com.oficina48.domain.model.Peca;
import br.com.oficina48.domain.repository.PecaRepository;
import br.com.oficina48.infrastructure.exception.EntityNotFoundException;

public class BuscarPecaPorIdUseCase {

    private final PecaRepository repository;

    public BuscarPecaPorIdUseCase(PecaRepository repository) {
        this.repository = repository;
    }

    public Peca executar(Long id) {

        return this.repository.buscarPorId(id)
                .orElseThrow(() -> new EntityNotFoundException("Peça com id [%s] não encontrado", id));
    }
}
