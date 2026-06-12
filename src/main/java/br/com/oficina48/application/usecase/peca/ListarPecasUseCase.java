package br.com.oficina48.application.usecase.peca;

import br.com.oficina48.domain.model.Peca;
import br.com.oficina48.domain.repository.PecaRepository;

import java.util.List;

public class ListarPecasUseCase {

    private final PecaRepository repository;

    public ListarPecasUseCase(PecaRepository repository) {
        this.repository = repository;
    }

    public List<Peca> executar() {
        return this.repository.listarTodos();
    }
}
