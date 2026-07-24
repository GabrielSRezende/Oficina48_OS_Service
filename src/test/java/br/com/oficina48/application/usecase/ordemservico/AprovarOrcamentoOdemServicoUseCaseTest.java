package br.com.oficina48.application.usecase.ordemservico;

import br.com.oficina48.domain.enums.StatusOrdemServico;
import br.com.oficina48.domain.model.OrdemServico;
import br.com.oficina48.domain.repository.OrdemServicoRepository;
import br.com.oficina48.infrastructure.messaging.event.ExecucaoSolicitadaEvent;
import br.com.oficina48.infrastructure.messaging.event.OrcamentoAprovadoEvent;
import br.com.oficina48.infrastructure.messaging.producer.SqsProducer;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AprovarOrcamentoOdemServicoUseCaseTest {

    @Test
    void deveAprovarOrcamentoEEnviarExecucao() {
        OrdemServicoRepository repository = mock(OrdemServicoRepository.class);
        BuscarOrdemServicoPorIdUseCase buscar = mock(BuscarOrdemServicoPorIdUseCase.class);
        SqsProducer sqsProducer = mock(SqsProducer.class);
        AprovarOrcamentoOdemServicoUseCase useCase = new AprovarOrcamentoOdemServicoUseCase(repository, buscar, sqsProducer);
        OrdemServico ordem = new OrdemServico();
        ordem.setId(1L);
        ordem.setSagaId("saga");
        ordem.setStatus(StatusOrdemServico.AGUARDANDO_APROVACAO);
        ordem.setDataAbertura(LocalDateTime.now().minusHours(1));
        when(buscar.executar(1L)).thenReturn(ordem);

        useCase.executar(new OrcamentoAprovadoEvent("saga", "evt", LocalDateTime.now(), 1L));

        assertEquals(StatusOrdemServico.EM_EXECUCAO, ordem.getStatus());
        verify(repository).salvar(ordem);
        ArgumentCaptor<ExecucaoSolicitadaEvent> captor = ArgumentCaptor.forClass(ExecucaoSolicitadaEvent.class);
        verify(sqsProducer).enviarExecucaoSolicitada(captor.capture());
        assertEquals("saga", captor.getValue().sagaId());
    }

    @Test
    void deveSalvarNovamenteQuandoProducerFalhar() {
        OrdemServicoRepository repository = mock(OrdemServicoRepository.class);
        BuscarOrdemServicoPorIdUseCase buscar = mock(BuscarOrdemServicoPorIdUseCase.class);
        SqsProducer sqsProducer = mock(SqsProducer.class);
        AprovarOrcamentoOdemServicoUseCase useCase = new AprovarOrcamentoOdemServicoUseCase(repository, buscar, sqsProducer);
        OrdemServico ordem = new OrdemServico();
        ordem.setId(1L);
        ordem.setSagaId("saga");
        ordem.setStatus(StatusOrdemServico.AGUARDANDO_APROVACAO);
        ordem.setDataAbertura(LocalDateTime.now().minusHours(1));
        when(buscar.executar(1L)).thenReturn(ordem);
        doThrow(new RuntimeException("falha")).when(sqsProducer).enviarExecucaoSolicitada(org.mockito.ArgumentMatchers.any());

        OrcamentoAprovadoEvent evento = new OrcamentoAprovadoEvent("saga", "evt", LocalDateTime.now(), 1L);
        assertThrows(RuntimeException.class, () -> useCase.executar(evento));
        verify(repository, times(2)).salvar(ordem);
    }
}
