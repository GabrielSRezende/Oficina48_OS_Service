package br.com.oficina48.application.usecase.insumo;

import br.com.oficina48.domain.model.Insumo;
import br.com.oficina48.domain.repository.InsumoRepository;
import br.com.oficina48.infrastructure.exception.EntityAlreadyExistsException;

public class CriarInsumoUseCase {

    private final InsumoRepository repository;

    public CriarInsumoUseCase(InsumoRepository repository) {
        this.repository = repository;
    }

    public Insumo executar(Insumo insumo) {
        if (repository.buscarPorNome(insumo.getNome()).isPresent()) {
            throw new EntityAlreadyExistsException("Já existe um insumo cadastrado com o nome [%s].", insumo.getNome());
        }
        return this.repository.salvar(insumo);
    }
}
