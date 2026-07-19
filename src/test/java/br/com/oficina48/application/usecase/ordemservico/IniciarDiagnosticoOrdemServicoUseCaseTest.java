package br.com.oficina48.application.usecase.ordemservico;

import br.com.oficina48.domain.enums.StatusOrdemServico;
import br.com.oficina48.domain.model.OrdemServico;
import br.com.oficina48.domain.model.Veiculo;
import br.com.oficina48.domain.repository.OrdemServicoRepository;
import br.com.oficina48.infrastructure.messaging.event.DiagnosticoSolicitadoEvent;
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

class IniciarDiagnosticoOrdemServicoUseCaseTest {

    @Test
    void deveIniciarDiagnosticoEEnviarEvento() {
        BuscarOrdemServicoPorIdUseCase buscar = mock(BuscarOrdemServicoPorIdUseCase.class);
        OrdemServicoRepository repository = mock(OrdemServicoRepository.class);
        SqsProducer sqsProducer = mock(SqsProducer.class);
        IniciarDiagnosticoOrdemServicoUseCase useCase = new IniciarDiagnosticoOrdemServicoUseCase(repository, buscar, sqsProducer);
        OrdemServico ordem = ordemRecebida();
        when(buscar.executar(1L)).thenReturn(ordem);

        useCase.executar(1L);

        assertEquals(StatusOrdemServico.EM_DIAGNOSTICO, ordem.getStatus());
        verify(repository).salvar(ordem);
        ArgumentCaptor<DiagnosticoSolicitadoEvent> captor = ArgumentCaptor.forClass(DiagnosticoSolicitadoEvent.class);
        verify(sqsProducer).enviarDiagnosticoSolicitado(captor.capture());
        assertEquals(ordem.getId(), captor.getValue().ordemServicoId());
    }

    @Test
    void deveSalvarENcaoMascararFalhaDoProducer() {
        BuscarOrdemServicoPorIdUseCase buscar = mock(BuscarOrdemServicoPorIdUseCase.class);
        OrdemServicoRepository repository = mock(OrdemServicoRepository.class);
        SqsProducer sqsProducer = mock(SqsProducer.class);
        IniciarDiagnosticoOrdemServicoUseCase useCase = new IniciarDiagnosticoOrdemServicoUseCase(repository, buscar, sqsProducer);
        OrdemServico ordem = ordemRecebida();
        when(buscar.executar(1L)).thenReturn(ordem);
        doThrow(new RuntimeException("falha")).when(sqsProducer).enviarDiagnosticoSolicitado(org.mockito.ArgumentMatchers.any());

        assertThrows(RuntimeException.class, () -> useCase.executar(1L));
        verify(repository, times(2)).salvar(ordem);
    }

    private OrdemServico ordemRecebida() {
        OrdemServico ordem = new OrdemServico();
        ordem.setId(1L);
        ordem.setSagaId("saga");
        ordem.setStatus(StatusOrdemServico.RECEBIDA);
        ordem.setDataAbertura(LocalDateTime.now().minusHours(1));
        Veiculo veiculo = new Veiculo();
        veiculo.setId(10L);
        veiculo.setPlaca("ABC1234");
        veiculo.setModelo("Ka");
        ordem.setVeiculo(veiculo);
        return ordem;
    }
}
