package br.com.oficina48.application.usecase.cliente;

import br.com.oficina48.domain.model.Cliente;
import br.com.oficina48.domain.repository.ClienteRepository;
import br.com.oficina48.infrastructure.exception.EntityNotFoundException;

public class BuscarClientePorDocumentoUseCase {

    private final ClienteRepository repository;

    public BuscarClientePorDocumentoUseCase(ClienteRepository repository) {
        this.repository = repository;
    }

    public Cliente executar(String documento) {
        return repository.buscarPorDocumento(documento)
                .orElseThrow(() -> new EntityNotFoundException("Cliente com documento [%s] não encontrado", documento));
    }
}
