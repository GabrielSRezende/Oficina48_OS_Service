package br.com.oficina48.application.usecase.peca;

import br.com.oficina48.domain.model.Peca;
import br.com.oficina48.domain.repository.PecaRepository;
import br.com.oficina48.infrastructure.exception.EntityAlreadyExistsException;

public class CriarPecaUseCase {

    private final PecaRepository repository;

    public CriarPecaUseCase(PecaRepository repository) {
        this.repository = repository;
    }

    public Peca executar(Peca peca) {
        if (repository.buscarPorCodigoFabricante(peca.getCodigoFabricante()).isPresent()) {
            throw new EntityAlreadyExistsException(
                    "Já existe peça com código do fabricante [%s].",
                    peca.getCodigoFabricante()
            );
        }
        return this.repository.salvar(peca);
    }
}
