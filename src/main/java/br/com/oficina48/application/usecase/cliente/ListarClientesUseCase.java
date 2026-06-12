package br.com.oficina48.application.usecase.cliente;

import br.com.oficina48.domain.model.Cliente;
import br.com.oficina48.domain.repository.ClienteRepository;

import java.util.List;

public class ListarClientesUseCase {

    private final ClienteRepository repository;

    public ListarClientesUseCase(
            ClienteRepository repository
    ) {
        this.repository = repository;
    }

    public List<Cliente> executar() { return repository.listarTodos(); }
}
