package br.com.oficina48.application.usecase.ordemservico;

import br.com.oficina48.domain.model.OrdemServico;
import br.com.oficina48.domain.repository.OrdemServicoRepository;

public class DeletarOrdemServicoUseCase {

    private final BuscarOrdemServicoPorIdUseCase buscarOrdemServicoPorIdUseCase;
    private final OrdemServicoRepository repository;

    public DeletarOrdemServicoUseCase(BuscarOrdemServicoPorIdUseCase buscarOrdemServicoPorIdUseCase, OrdemServicoRepository repository) {
        this.buscarOrdemServicoPorIdUseCase = buscarOrdemServicoPorIdUseCase;
        this.repository = repository;
    }

    public void executar(Long id) {
        OrdemServico ordemServico = buscarOrdemServicoPorIdUseCase.executar(id);
        repository.deletar(id);
    }
}
