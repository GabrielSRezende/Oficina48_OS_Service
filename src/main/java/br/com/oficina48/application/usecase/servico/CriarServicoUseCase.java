package br.com.oficina48.application.usecase.servico;

import br.com.oficina48.domain.model.Servico;
import br.com.oficina48.domain.repository.ServicoRepository;
import br.com.oficina48.infrastructure.exception.EntityAlreadyExistsException;
import org.springframework.stereotype.Service;

@Service
public class CriarServicoUseCase {
    private final ServicoRepository servicoRepository;

    public CriarServicoUseCase(ServicoRepository servicoRepository) {
        this.servicoRepository = servicoRepository;
    }

    public Servico executar(Servico servico) {
        if (this.servicoRepository.buscarPorNome(servico.getNome()).isPresent()) {
            throw new EntityAlreadyExistsException("Já existe serviço com nome [%s].", servico.getNome());
        }
        return this.servicoRepository.save(servico);
    }

}
