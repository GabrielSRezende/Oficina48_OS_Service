package br.com.oficina48.application.usecase.servico;

import br.com.oficina48.domain.model.Servico;
import br.com.oficina48.domain.repository.ServicoRepository;
import br.com.oficina48.infrastructure.exception.EntityNotFoundException;

public class BuscarServicoPorIdUseCase {

    private final ServicoRepository repository;

    public BuscarServicoPorIdUseCase(ServicoRepository repository) {
        this.repository = repository;
    }

    public Servico executar(Long id) {
        return this.repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Serviço com id [%s] não encontrado", id));
    }
}
