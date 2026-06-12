package br.com.oficina48.application.usecase.cliente;

import br.com.oficina48.domain.model.Cliente;
import br.com.oficina48.domain.repository.ClienteRepository;
import br.com.oficina48.infrastructure.exception.EntityNotFoundException;

public class BuscarClientePorIdUseCase {

    private final ClienteRepository repository;

    public BuscarClientePorIdUseCase(
            ClienteRepository repository
    ) {
        this.repository = repository;
    }

    public Cliente executar(Long id) {
        return repository.buscarPorId(id)
                .orElseThrow(() -> new EntityNotFoundException("Cliente com id [%s] não encontrado", id));
    }
}
