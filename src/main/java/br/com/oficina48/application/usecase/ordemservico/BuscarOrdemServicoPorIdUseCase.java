package br.com.oficina48.application.usecase.ordemservico;

import br.com.oficina48.domain.model.OrdemServico;
import br.com.oficina48.domain.repository.OrdemServicoRepository;
import br.com.oficina48.infrastructure.exception.EntityNotFoundException;

public class BuscarOrdemServicoPorIdUseCase {

    private final OrdemServicoRepository repository;

    public BuscarOrdemServicoPorIdUseCase(OrdemServicoRepository repository) {
        this.repository = repository;
    }

    public OrdemServico executar(Long id) {
        return this.repository.buscarPorId(id)
                .orElseThrow(() -> new EntityNotFoundException("Ordem de Serviço com id [%s] não encontrada", id));
    }
}
