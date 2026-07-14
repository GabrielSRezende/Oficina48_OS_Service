package br.com.oficina48.application.usecase.ordemservico;

import br.com.oficina48.domain.enums.StatusOrdemServico;
import br.com.oficina48.domain.model.OrdemServico;
import br.com.oficina48.domain.repository.OrdemServicoRepository;
import br.com.oficina48.infrastructure.messaging.event.FalhaPagamentoEvent;
import br.com.oficina48.infrastructure.messaging.event.FaturamentoFalhouEvent;
import org.springframework.transaction.annotation.Transactional;

public class ReverterFinalizacaoPorFalhaFaturamentoUseCase {

    private final OrdemServicoRepository repository;

    public ReverterFinalizacaoPorFalhaFaturamentoUseCase(OrdemServicoRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public void executar(FalhaPagamentoEvent evento) {
        reverterSeFinalizada(evento.sagaId());
    }

    @Transactional
    public void executar(FaturamentoFalhouEvent evento) {
        reverterSeFinalizada(evento.sagaId());
    }

    private void reverterSeFinalizada(String sagaId) {
        repository.buscarPorSagaId(sagaId).ifPresent(this::reverterParaEmExecucaoSeFinalizada);
    }

    private void reverterParaEmExecucaoSeFinalizada(OrdemServico ordemServico) {
        if (ordemServico.getStatus() == StatusOrdemServico.FINALIZADA) {
            ordemServico.setStatus(StatusOrdemServico.EM_EXECUCAO);
            repository.salvar(ordemServico);
        }
    }
}
