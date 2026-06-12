package br.com.oficina48.application.usecase.insumo;

import br.com.oficina48.domain.model.Insumo;
import br.com.oficina48.domain.repository.InsumoRepository;

public class AtualizarInsumoUseCase {

    private final InsumoRepository repository;
    private final BuscarInsumoPorIdUseCase buscarInsumoPorIdUseCase;

    public AtualizarInsumoUseCase(InsumoRepository repository, BuscarInsumoPorIdUseCase buscarInsumoPorIdUseCase) {
        this.repository = repository;
        this.buscarInsumoPorIdUseCase = buscarInsumoPorIdUseCase;
    }

    public Insumo executar(Long id, Insumo insumo) {
        Insumo insumoEncontrado = buscarInsumoPorIdUseCase.executar(id);

        insumoEncontrado.atualizarDados(insumo.getNome(), insumo.getUnidade(), insumo.getPrecoUnitario(), insumo.getQuantidadeEstoque());
        return repository.salvar(insumoEncontrado);
    }
}
