package br.com.oficina48.application.usecase.insumo;

import br.com.oficina48.domain.repository.InsumoRepository;

public class DeletarInsumoUseCase {

    private final InsumoRepository repository;
    private final BuscarInsumoPorIdUseCase buscarInsumoPorIdUseCase;

    public DeletarInsumoUseCase(InsumoRepository repository, BuscarInsumoPorIdUseCase buscarInsumoPorIdUseCase) {
        this.repository = repository;
        this.buscarInsumoPorIdUseCase = buscarInsumoPorIdUseCase;
    }

    public void executar(Long id) {
        buscarInsumoPorIdUseCase.executar(id);
        repository.deletar(id);
    }
}
