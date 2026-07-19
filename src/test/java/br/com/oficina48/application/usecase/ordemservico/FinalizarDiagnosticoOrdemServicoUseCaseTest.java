package br.com.oficina48.application.usecase.ordemservico;

import br.com.oficina48.application.service.OrcamentoTotalCalculatorService;
import br.com.oficina48.domain.enums.StatusOrdemServico;
import br.com.oficina48.domain.model.OrdemServico;
import br.com.oficina48.domain.model.Veiculo;
import br.com.oficina48.domain.repository.OrdemServicoRepository;
import br.com.oficina48.infrastructure.messaging.event.DiagnosticoFinalizadoEvent;
import br.com.oficina48.infrastructure.messaging.event.DiagnosticoItemEvent;
import br.com.oficina48.infrastructure.messaging.event.OrcamentoSolicitadoEvent;
import br.com.oficina48.infrastructure.messaging.producer.SqsProducer;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class FinalizarDiagnosticoOrdemServicoUseCaseTest {

    @Test
    void deveFinalizarDiagnosticoEEnviarOrcamentoSolicitado() {
        OrdemServicoRepository repository = mock(OrdemServicoRepository.class);
        BuscarOrdemServicoPorIdUseCase buscar = mock(BuscarOrdemServicoPorIdUseCase.class);
        SqsProducer sqsProducer = mock(SqsProducer.class);
        OrcamentoTotalCalculatorService calculator = mock(OrcamentoTotalCalculatorService.class);
        FinalizarDiagnosticoOrdemServicoUseCase useCase = new FinalizarDiagnosticoOrdemServicoUseCase(repository, buscar, sqsProducer, calculator);
        OrdemServico ordem = ordemEmDiagnostico();
        DiagnosticoFinalizadoEvent evento = eventoDiagnostico();
        when(buscar.executar(1L)).thenReturn(ordem);
        when(calculator.calcular(evento.insumos(), evento.pecas(), evento.servicos())).thenReturn(BigDecimal.valueOf(60));

        useCase.executar(evento);

        assertEquals(StatusOrdemServico.AGUARDANDO_APROVACAO, ordem.getStatus());
        assertEquals(BigDecimal.valueOf(60), ordem.getValorOrcamento());
        verify(repository).salvar(ordem);
        ArgumentCaptor<OrcamentoSolicitadoEvent> captor = ArgumentCaptor.forClass(OrcamentoSolicitadoEvent.class);
        verify(sqsProducer).enviarOrcamentoSolicitado(captor.capture());
        assertEquals(BigDecimal.valueOf(60), captor.getValue().valorTotal());
    }

    @Test
    void deveSalvarNovamenteQuandoProducerFalhar() {
        OrdemServicoRepository repository = mock(OrdemServicoRepository.class);
        BuscarOrdemServicoPorIdUseCase buscar = mock(BuscarOrdemServicoPorIdUseCase.class);
        SqsProducer sqsProducer = mock(SqsProducer.class);
        OrcamentoTotalCalculatorService calculator = mock(OrcamentoTotalCalculatorService.class);
        FinalizarDiagnosticoOrdemServicoUseCase useCase = new FinalizarDiagnosticoOrdemServicoUseCase(repository, buscar, sqsProducer, calculator);
        OrdemServico ordem = ordemEmDiagnostico();
        DiagnosticoFinalizadoEvent evento = eventoDiagnostico();
        when(buscar.executar(1L)).thenReturn(ordem);
        when(calculator.calcular(evento.insumos(), evento.pecas(), evento.servicos())).thenReturn(BigDecimal.TEN);
        doThrow(new RuntimeException("falha")).when(sqsProducer).enviarOrcamentoSolicitado(org.mockito.ArgumentMatchers.any());

        assertThrows(RuntimeException.class, () -> useCase.executar(evento));
        verify(repository, times(2)).salvar(ordem);
    }

    private OrdemServico ordemEmDiagnostico() {
        OrdemServico ordem = new OrdemServico();
        ordem.setId(1L);
        ordem.setSagaId("saga");
        ordem.setStatus(StatusOrdemServico.EM_DIAGNOSTICO);
        Veiculo veiculo = new Veiculo();
        veiculo.setId(10L);
        veiculo.setPlaca("ABC1234");
        ordem.setVeiculo(veiculo);
        return ordem;
    }

    private DiagnosticoFinalizadoEvent eventoDiagnostico() {
        List<DiagnosticoItemEvent> itens = List.of(new DiagnosticoItemEvent("1", "item", BigDecimal.TEN, 1));
        return new DiagnosticoFinalizadoEvent("saga", "evt", LocalDateTime.now(), 1L, 10L, "ABC1234", "Ka", itens, itens, itens);
    }
}
