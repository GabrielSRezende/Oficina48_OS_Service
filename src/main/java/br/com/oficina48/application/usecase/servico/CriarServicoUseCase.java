package br.com.oficina48.application.usecase.servico;

import br.com.oficina48.domain.model.Servico;
import br.com.oficina48.domain.repository.ServicoRepository;
import org.springframework.stereotype.Service;

@Service
public class CriarServicoUseCase {
    private final ServicoRepository servicoRepository;

    public CriarServicoUseCase(ServicoRepository servicoRepository) {
        this.servicoRepository = servicoRepository;
    }

    public Servico executar(Servico servico) {
        return this.servicoRepository.save(servico);
    }

}
