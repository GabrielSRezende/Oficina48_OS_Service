package br.com.oficina48.application.usecase.peca;

import br.com.oficina48.domain.model.Peca;
import br.com.oficina48.domain.repository.PecaRepository;

public class CriarPecaUseCase {

    private final PecaRepository repository;

    public CriarPecaUseCase(PecaRepository repository) {
        this.repository = repository;
    }

    public Peca executar(Peca peca) {
        return this.repository.salvar(peca);
    }
}
