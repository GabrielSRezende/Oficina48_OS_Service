package br.com.oficina48.application.usecase.ordemservico;

import br.com.oficina48.domain.model.OrdemServico;
import br.com.oficina48.domain.repository.OrdemServicoRepository;

import java.util.List;

public class ListarOrdensServicoAtivasOrdenadasUseCase {

    private final OrdemServicoRepository repository;

    public ListarOrdensServicoAtivasOrdenadasUseCase(OrdemServicoRepository repository) {
        this.repository = repository;
    }

    public List<OrdemServico> executar() {
        return this.repository.listarAtivasOrdenadas();
    }
}
