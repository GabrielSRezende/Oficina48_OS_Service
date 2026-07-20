package br.com.oficina48.application.usecase.ordemservico;

import br.com.oficina48.domain.enums.MotivoErroBilling;
import br.com.oficina48.domain.enums.StatusOrdemServico;
import br.com.oficina48.domain.model.OrdemServico;
import br.com.oficina48.domain.model.Veiculo;
import br.com.oficina48.domain.repository.OrdemServicoRepository;
import br.com.oficina48.infrastructure.messaging.event.DiagnosticoSolicitadoEvent;
import br.com.oficina48.infrastructure.messaging.event.OrcamentoReprovadoEvent;
import br.com.oficina48.infrastructure.messaging.producer.SqsProducer;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class RecusarOrcamentoOrdemServicoUseCaseTest {

    @Test
    void deveRecusarOrcamentoCriarNovaOsEReiniciarDiagnostico() {
        OrdemServicoRepository repository = mock(OrdemServicoRepository.class);
        BuscarOrdemServicoPorIdUseCase buscar = mock(BuscarOrdemServicoPorIdUseCase.class);
        CriarOrdemServicoUseCase criar = mock(CriarOrdemServicoUseCase.class);
        SqsProducer sqsProducer = mock(SqsProducer.class);
        RecusarOrcamentoOrdemServicoUseCase useCase = new RecusarOrcamentoOrdemServicoUseCase(repository, buscar, criar, sqsProducer);
        OrdemServico cancelada = ordemAguardando();
        OrdemServico nova = new OrdemServico();
        nova.setId(2L);
        nova.setSagaId("saga-2");
        nova.setVeiculo(cancelada.getVeiculo());
        when(buscar.executar(1L)).thenReturn(cancelada);
        when(criar.executar(cancelada)).thenReturn(nova);

        useCase.executar(new OrcamentoReprovadoEvent(1L, "saga-1", MotivoErroBilling.ORCAMENTO_REJEITADO_PELO_CLIENTE));

        assertEquals(StatusOrdemServico.CANCELADA, cancelada.getStatus());
        assertEquals(MotivoErroBilling.ORCAMENTO_REJEITADO_PELO_CLIENTE.name(), cancelada.getMotivoErro().name());
        verify(sqsProducer).enviarOrcamentoRecusadoParaExecution(org.mockito.ArgumentMatchers.any());
        verify(repository).salvar(cancelada);
        ArgumentCaptor<DiagnosticoSolicitadoEvent> captor = ArgumentCaptor.forClass(DiagnosticoSolicitadoEvent.class);
        verify(sqsProducer).enviarDiagnosticoSolicitado(captor.capture());
        assertEquals(2L, captor.getValue().ordemServicoId());
    }

    private OrdemServico ordemAguardando() {
        OrdemServico ordem = new OrdemServico();
        ordem.setId(1L);
        ordem.setSagaId("saga-1");
        ordem.setStatus(StatusOrdemServico.AGUARDANDO_APROVACAO);
        ordem.setDataAbertura(LocalDateTime.now().minusHours(1));
        Veiculo veiculo = new Veiculo();
        veiculo.setId(10L);
        veiculo.setPlaca("ABC1234");
        veiculo.setModelo("Ka");
        ordem.setVeiculo(veiculo);
        return ordem;
    }
}
