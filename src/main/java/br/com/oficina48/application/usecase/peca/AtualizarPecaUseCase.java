package br.com.oficina48.application.usecase.peca;

import br.com.oficina48.domain.model.Peca;
import br.com.oficina48.domain.repository.PecaRepository;

public class AtualizarPecaUseCase {

    private final PecaRepository repository;
    private final BuscarPecaPorIdUseCase buscarPecaPorIdUseCase;

    public AtualizarPecaUseCase(PecaRepository repository, BuscarPecaPorIdUseCase buscarPecaPorIdUseCase) {
        this.repository = repository;
        this.buscarPecaPorIdUseCase = buscarPecaPorIdUseCase;
    }

    public Peca executar(Long id, Peca peca) {
        Peca pecaEncontrada = buscarPecaPorIdUseCase.executar(id);

        pecaEncontrada.atualizarDados(peca.getNome(), peca.getCodigoFabricante(), peca.getPreco(), peca.getQuantidadeEstoque());

        return this.repository.salvar(pecaEncontrada);
    }
}
