package br.com.oficina48.application.usecase.ordemservico;

import br.com.oficina48.domain.enums.StatusOrdemServico;
import br.com.oficina48.domain.model.OrdemServico;
import br.com.oficina48.domain.model.Veiculo;
import br.com.oficina48.domain.repository.OrdemServicoRepository;
import br.com.oficina48.infrastructure.messaging.event.ExecucaoFinalizadaEvent;
import br.com.oficina48.infrastructure.messaging.event.FaturamentoSolicitadoEvent;
import br.com.oficina48.infrastructure.messaging.producer.SqsProducer;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class FinalizarOrdemServicoUseCaseTest {

    @Test
    void deveFinalizarPorId() {
        BuscarOrdemServicoPorIdUseCase buscar = mock(BuscarOrdemServicoPorIdUseCase.class);
        OrdemServicoRepository repository = mock(OrdemServicoRepository.class);
        SqsProducer sqsProducer = mock(SqsProducer.class);
        FinalizarOrdemServicoUseCase useCase = new FinalizarOrdemServicoUseCase(repository, buscar, sqsProducer);
        OrdemServico ordem = ordemEmExecucao();
        when(buscar.executar(1L)).thenReturn(ordem);

        useCase.executar(1L);

        assertEquals(StatusOrdemServico.FINALIZADA, ordem.getStatus());
        verify(repository).salvar(ordem);
        ArgumentCaptor<FaturamentoSolicitadoEvent> captor = ArgumentCaptor.forClass(FaturamentoSolicitadoEvent.class);
        verify(sqsProducer).enviarFaturamentoSolicitado(captor.capture());
        assertEquals(BigDecimal.TEN, captor.getValue().valor());
    }

    @Test
    void deveFinalizarPorEvento() {
        BuscarOrdemServicoPorIdUseCase buscar = mock(BuscarOrdemServicoPorIdUseCase.class);
        OrdemServicoRepository repository = mock(OrdemServicoRepository.class);
        SqsProducer sqsProducer = mock(SqsProducer.class);
        FinalizarOrdemServicoUseCase useCase = new FinalizarOrdemServicoUseCase(repository, buscar, sqsProducer);
        OrdemServico ordem = ordemEmExecucao();
        when(buscar.executar(1L)).thenReturn(ordem);

        useCase.executar(new ExecucaoFinalizadaEvent("saga", "evt", LocalDateTime.now(), 1L));

        assertEquals(StatusOrdemServico.FINALIZADA, ordem.getStatus());
        verify(repository).salvar(ordem);
    }

    private OrdemServico ordemEmExecucao() {
        OrdemServico ordem = new OrdemServico();
        ordem.setId(1L);
        ordem.setSagaId("saga");
        ordem.setStatus(StatusOrdemServico.EM_EXECUCAO);
        ordem.setDataAbertura(LocalDateTime.now().minusHours(1));
        ordem.setValorOrcamento(BigDecimal.TEN);
        Veiculo veiculo = new Veiculo();
        veiculo.setId(10L);
        veiculo.setPlaca("ABC1234");
        ordem.setVeiculo(veiculo);
        return ordem;
    }
}
