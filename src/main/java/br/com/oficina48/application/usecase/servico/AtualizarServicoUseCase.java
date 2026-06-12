package br.com.oficina48.application.usecase.servico;

import br.com.oficina48.domain.model.Servico;
import br.com.oficina48.domain.repository.ServicoRepository;

public class AtualizarServicoUseCase {

    private final ServicoRepository servicoRepository;
    private final BuscarServicoPorIdUseCase buscarServicoPorIdUseCase;

    public AtualizarServicoUseCase(ServicoRepository servicoRepository, BuscarServicoPorIdUseCase buscarServicoPorIdUseCase) {
        this.servicoRepository = servicoRepository;
        this.buscarServicoPorIdUseCase = buscarServicoPorIdUseCase;
    }

    public Servico executar(Long servicoId, Servico servico) {
        final var servicoEncontrado = this.buscarServicoPorIdUseCase.executar(servicoId);
        servicoEncontrado.atualizarDados(servico.getNome(), servico.getDescricao(), servico.getPrecoBase());
        return this.servicoRepository.save(servicoEncontrado);

    }
}
