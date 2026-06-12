package br.com.oficina48.application.usecase.servico;

import br.com.oficina48.domain.repository.ServicoRepository;

public class ExcluirServicoUseCase {
    private final ServicoRepository servicoRepository;
    private final BuscarServicoPorIdUseCase buscarServicoPorIdUseCase;

    public ExcluirServicoUseCase(ServicoRepository servicoRepository, BuscarServicoPorIdUseCase buscarServicoPorIdUseCase) {
        this.servicoRepository = servicoRepository;
        this.buscarServicoPorIdUseCase = buscarServicoPorIdUseCase;
    }

    public void executar(Long id) {
        this.buscarServicoPorIdUseCase.executar(id);
        this.servicoRepository.deleteById(id);
    }

}
