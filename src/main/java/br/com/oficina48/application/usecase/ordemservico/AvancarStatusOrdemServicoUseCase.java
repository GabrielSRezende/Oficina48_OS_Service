package br.com.oficina48.application.usecase.ordemservico;

import br.com.oficina48.domain.model.OrdemServico;
import br.com.oficina48.domain.repository.OrdemServicoRepository;

public class AvancarStatusOrdemServicoUseCase {

    private final BuscarOrdemServicoPorIdUseCase buscarOrdemServicoPorIdUseCase;
    private final OrdemServicoRepository repository;

    public AvancarStatusOrdemServicoUseCase(OrdemServicoRepository repository, BuscarOrdemServicoPorIdUseCase buscarOrdemServicoPorIdUseCase) {
        this.repository = repository;
        this.buscarOrdemServicoPorIdUseCase = buscarOrdemServicoPorIdUseCase;
    }

    public void executar(Long id) {
        OrdemServico os = buscarOrdemServicoPorIdUseCase.executar(id);
        os.avancarStatus();
        repository.salvar(os);
    }
}
