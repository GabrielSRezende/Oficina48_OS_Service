package br.com.oficina48.application.usecase.veiculo;

import br.com.oficina48.domain.model.Veiculo;
import br.com.oficina48.domain.repository.VeiculoRepository;

import java.util.List;

public class BuscarVeiculoPorClienteUseCase {

    private final VeiculoRepository repository;

    public BuscarVeiculoPorClienteUseCase(VeiculoRepository repository) {
        this.repository = repository;
    }

    public List<Veiculo> executar(Long id) {
        return this.repository.buscarPorClienteId(id);
    }
}
