package br.com.oficina48.application.usecase.ordemservico;

import br.com.oficina48.domain.model.OrdemServico;
import br.com.oficina48.domain.repository.OrdemServicoRepository;

import java.util.List;

public class ListarOrdensServicoUseCase {

    private final OrdemServicoRepository repository;

    public ListarOrdensServicoUseCase(OrdemServicoRepository repository) {
        this.repository = repository;
    }

    public List<OrdemServico> executar() {
        return this.repository.listarTodas();
    }
}
