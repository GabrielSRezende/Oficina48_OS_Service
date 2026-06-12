package br.com.oficina48.application.usecase.veiculo;

import br.com.oficina48.domain.model.Veiculo;
import br.com.oficina48.domain.repository.VeiculoRepository;

import java.util.List;

public class ListarVeiculosUseCase {

    private final VeiculoRepository repository;

    public ListarVeiculosUseCase(VeiculoRepository repository) {
        this.repository = repository;
    }

    public List<Veiculo> executar() {
        return this.repository.listarTodos();
    }
}
