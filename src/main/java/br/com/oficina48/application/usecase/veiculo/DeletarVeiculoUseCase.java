package br.com.oficina48.application.usecase.veiculo;

import br.com.oficina48.domain.repository.VeiculoRepository;

public class DeletarVeiculoUseCase {

    private final VeiculoRepository repository;
    private final BuscarVeiculoPorIdUseCase buscarVeiculoPorIdUseCase;

    public DeletarVeiculoUseCase(VeiculoRepository repository, BuscarVeiculoPorIdUseCase buscarVeiculoPorIdUseCase) {
        this.repository = repository;
        this.buscarVeiculoPorIdUseCase = buscarVeiculoPorIdUseCase;
    }

    public void executar(Long id) {
        this.buscarVeiculoPorIdUseCase.executar(id);
        this.repository.deletar(id);
    }
}
