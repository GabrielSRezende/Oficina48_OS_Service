package br.com.oficina48.application.usecase.servico;

import br.com.oficina48.domain.model.Servico;
import br.com.oficina48.domain.repository.ServicoRepository;

import java.util.List;

public class ListarServicoUseCase {
    private final ServicoRepository servicoRepository;

    public ListarServicoUseCase(ServicoRepository servicoRepository) {
        this.servicoRepository = servicoRepository;
    }

    public List<Servico> executar() {
        return this.servicoRepository.findAll();
    }

}
