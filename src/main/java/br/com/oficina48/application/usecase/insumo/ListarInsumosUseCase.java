package br.com.oficina48.application.usecase.insumo;

import br.com.oficina48.domain.model.Insumo;
import br.com.oficina48.domain.repository.InsumoRepository;

import java.util.List;

public class ListarInsumosUseCase {

    private final InsumoRepository repository;

    public ListarInsumosUseCase(InsumoRepository repository) {
        this.repository = repository;
    }

    public List<Insumo> executar() {
        return repository.listarTodos();
    }
}
