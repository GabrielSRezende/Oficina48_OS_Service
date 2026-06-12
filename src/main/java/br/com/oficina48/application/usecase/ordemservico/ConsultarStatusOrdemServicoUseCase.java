package br.com.oficina48.application.usecase.ordemservico;

import br.com.oficina48.domain.enums.StatusOrdemServico;

public class ConsultarStatusOrdemServicoUseCase {

    private final BuscarOrdemServicoPorIdUseCase buscarOrdemServicoPorIdUseCase;

    public ConsultarStatusOrdemServicoUseCase(BuscarOrdemServicoPorIdUseCase buscarOrdemServicoPorIdUseCase) {
        this.buscarOrdemServicoPorIdUseCase = buscarOrdemServicoPorIdUseCase;
    }

    public StatusOrdemServico executar(Long id) {
        return buscarOrdemServicoPorIdUseCase.executar(id).getStatus();
    }
}
