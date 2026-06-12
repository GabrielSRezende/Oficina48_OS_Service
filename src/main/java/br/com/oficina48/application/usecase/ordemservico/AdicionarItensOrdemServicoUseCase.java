package br.com.oficina48.application.usecase.ordemservico;

import br.com.oficina48.application.dto.AdicionarItensInput;
import br.com.oficina48.domain.model.OrdemServico;
import br.com.oficina48.domain.repository.OrdemServicoRepository;

public class AdicionarItensOrdemServicoUseCase {

    private final OrdemServicoRepository repository;
    private final BuscarOrdemServicoPorIdUseCase buscarOrdemServicoPorIdUseCase;
    private final AdicionarServicosOrdemServicoUseCase adicionarServicosOrdemServicoUseCase;
    private final AdicionarPecasOrdemServicoUseCase adicionarPecasOrdemServicoUseCase;
    private final AdicionarInsumosOrdemServicoUseCase adicionarInsumosOrdemServicoUseCase;

    public AdicionarItensOrdemServicoUseCase(OrdemServicoRepository repository, BuscarOrdemServicoPorIdUseCase buscarOrdemServicoPorIdUseCase, AdicionarServicosOrdemServicoUseCase adicionarServicosOrdemServicoUseCase, AdicionarPecasOrdemServicoUseCase adicionarPecasOrdemServicoUseCase, AdicionarInsumosOrdemServicoUseCase adicionarInsumosOrdemServicoUseCase) {
        this.repository = repository;
        this.buscarOrdemServicoPorIdUseCase = buscarOrdemServicoPorIdUseCase;
        this.adicionarServicosOrdemServicoUseCase = adicionarServicosOrdemServicoUseCase;
        this.adicionarPecasOrdemServicoUseCase = adicionarPecasOrdemServicoUseCase;
        this.adicionarInsumosOrdemServicoUseCase = adicionarInsumosOrdemServicoUseCase;
    }

    public void executar(Long id, AdicionarItensInput input) {
        OrdemServico ordem = buscarOrdemServicoPorIdUseCase.executar(id);

        switch (input.tipo()) {
            case SERVICO -> adicionarServicosOrdemServicoUseCase.executar(ordem, input.itens());
            case PECA -> adicionarPecasOrdemServicoUseCase.executar(ordem, input.itens());
            case INSUMO -> adicionarInsumosOrdemServicoUseCase.executar(ordem, input.itens());
        }

        repository.salvar(ordem);
    }
}
