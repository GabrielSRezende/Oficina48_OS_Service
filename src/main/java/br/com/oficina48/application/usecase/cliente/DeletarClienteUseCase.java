package br.com.oficina48.application.usecase.cliente;

import br.com.oficina48.domain.repository.ClienteRepository;

public class DeletarClienteUseCase {

    private final ClienteRepository repository;
    private final BuscarClientePorIdUseCase buscarClientePorIdUseCase;

    public DeletarClienteUseCase(ClienteRepository repository, BuscarClientePorIdUseCase buscarClientePorIdUseCase) {
        this.repository = repository;
        this.buscarClientePorIdUseCase = buscarClientePorIdUseCase;
    }

    public void executar(Long id) {
        this.buscarClientePorIdUseCase.executar(id);
        this.repository.deletar(id);
    }
}
