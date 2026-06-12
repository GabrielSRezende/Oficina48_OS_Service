package br.com.oficina48.application.usecase.veiculo;

import br.com.oficina48.domain.model.Veiculo;
import br.com.oficina48.domain.repository.VeiculoRepository;
import br.com.oficina48.infrastructure.exception.EntityNotFoundException;

public class BuscarVeiculoPorIdUseCase {

    private final VeiculoRepository repository;

    public BuscarVeiculoPorIdUseCase(VeiculoRepository repository) {
        this.repository = repository;
    }

    public Veiculo executar(Long id) {
        return this.repository.buscarPorId(id)
                .orElseThrow(() -> new EntityNotFoundException("Veículo com id [%s] não encontrado", id));
    }
}
