package br.com.oficina48.application.usecase.peca;

import br.com.oficina48.domain.repository.PecaRepository;

public class DeletarPecaUseCase {

    private final PecaRepository repository;
    private final BuscarPecaPorIdUseCase buscarPecaPorIdUseCase;

    public DeletarPecaUseCase(PecaRepository repository, BuscarPecaPorIdUseCase buscarPecaPorIdUseCase) {
        this.repository = repository;
        this.buscarPecaPorIdUseCase = buscarPecaPorIdUseCase;
    }

    public void executar(Long id) {
        buscarPecaPorIdUseCase.executar(id);
        this.repository.deletar(id);
    }
}
