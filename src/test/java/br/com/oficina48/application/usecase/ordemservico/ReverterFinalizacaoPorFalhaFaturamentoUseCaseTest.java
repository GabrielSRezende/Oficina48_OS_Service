package br.com.oficina48.application.usecase.ordemservico;

import br.com.oficina48.domain.enums.StatusOrdemServico;
import br.com.oficina48.domain.model.OrdemServico;
import br.com.oficina48.domain.repository.OrdemServicoRepository;
import br.com.oficina48.infrastructure.messaging.event.FalhaPagamentoEvent;
import br.com.oficina48.infrastructure.messaging.event.FaturamentoFalhouEvent;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.junit.jupiter.api.Assertions.assertEquals;

class ReverterFinalizacaoPorFalhaFaturamentoUseCaseTest {

    @Test
    void deveVoltarParaEmExecucaoQuandoReceberFalhaPagamentoEOsEstiverFinalizada() {
        OrdemServicoRepository repository = mock(OrdemServicoRepository.class);
        ReverterFinalizacaoPorFalhaFaturamentoUseCase useCase =
                new ReverterFinalizacaoPorFalhaFaturamentoUseCase(repository);

        OrdemServico os = new OrdemServico();
        os.setId(10L);
        os.setSagaId("saga-1");
        os.setStatus(StatusOrdemServico.FINALIZADA);

        when(repository.buscarPorSagaId("saga-1")).thenReturn(Optional.of(os));

        useCase.executar(new FalhaPagamentoEvent(
                10L,
                "saga-1",
                BigDecimal.TEN,
                "MRCPAGO",
                "MP_API_EXCEPTION",
                "falha"
        ));

        assertEquals(StatusOrdemServico.EM_EXECUCAO, os.getStatus());
        verify(repository).salvar(any(OrdemServico.class));
    }

    @Test
    void deveVoltarParaEmExecucaoQuandoReceberFaturamentoFalhouEOsEstiverFinalizada() {
        OrdemServicoRepository repository = mock(OrdemServicoRepository.class);
        ReverterFinalizacaoPorFalhaFaturamentoUseCase useCase =
                new ReverterFinalizacaoPorFalhaFaturamentoUseCase(repository);

        OrdemServico os = new OrdemServico();
        os.setId(10L);
        os.setSagaId("saga-1");
        os.setStatus(StatusOrdemServico.FINALIZADA);

        when(repository.buscarPorSagaId("saga-1")).thenReturn(Optional.of(os));

        useCase.executar(new FaturamentoFalhouEvent(
                10L,
                "saga-1",
                "falha",
                BigDecimal.TEN
        ));

        assertEquals(StatusOrdemServico.EM_EXECUCAO, os.getStatus());
        verify(repository).salvar(any(OrdemServico.class));
    }

    @Test
    void naoDeveSalvarQuandoOsNaoEstiverFinalizada() {
        OrdemServicoRepository repository = mock(OrdemServicoRepository.class);
        ReverterFinalizacaoPorFalhaFaturamentoUseCase useCase =
                new ReverterFinalizacaoPorFalhaFaturamentoUseCase(repository);

        OrdemServico os = new OrdemServico();
        os.setSagaId("saga-1");
        os.setStatus(StatusOrdemServico.EM_EXECUCAO);

        when(repository.buscarPorSagaId("saga-1")).thenReturn(Optional.of(os));

        useCase.executar(new FaturamentoFalhouEvent(
                10L,
                "saga-1",
                "falha",
                BigDecimal.TEN
        ));

        verify(repository, never()).salvar(any(OrdemServico.class));
    }
}
