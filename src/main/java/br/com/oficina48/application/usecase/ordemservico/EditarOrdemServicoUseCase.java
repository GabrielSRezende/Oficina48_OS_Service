package br.com.oficina48.application.usecase.ordemservico;

import br.com.oficina48.application.dto.EditarOrdemServicoInput;
import br.com.oficina48.application.usecase.veiculo.BuscarVeiculoPorIdUseCase;
import br.com.oficina48.domain.model.OrdemServico;
import br.com.oficina48.domain.model.Veiculo;
import br.com.oficina48.domain.repository.OrdemServicoRepository;

public class EditarOrdemServicoUseCase {

    private final BuscarOrdemServicoPorIdUseCase buscarOrdemServicoPorIdUseCase;
    private final BuscarVeiculoPorIdUseCase buscarVeiculoPorIdUseCase;
    private final OrdemServicoRepository repository;

    public EditarOrdemServicoUseCase(
            BuscarOrdemServicoPorIdUseCase buscarOrdemServicoPorIdUseCase,
            BuscarVeiculoPorIdUseCase buscarVeiculoPorIdUseCase,
            OrdemServicoRepository repository) {
        this.buscarOrdemServicoPorIdUseCase = buscarOrdemServicoPorIdUseCase;
        this.buscarVeiculoPorIdUseCase = buscarVeiculoPorIdUseCase;
        this.repository = repository;
    }

    public OrdemServico executar(Long id, EditarOrdemServicoInput input) {
        OrdemServico ordem = buscarOrdemServicoPorIdUseCase.executar(id);

        Veiculo veiculo = null;
        if (input.veiculoId() != null) {
            veiculo = buscarVeiculoPorIdUseCase.executar(input.veiculoId());
        } else {
            veiculo = ordem.getVeiculo();
        }

        ordem.editar(veiculo, input.observacoes());

        return repository.salvar(ordem);
    }
}
