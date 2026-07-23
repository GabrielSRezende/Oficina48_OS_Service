package br.com.oficina48.infrastructure.messaging.consumer;

import br.com.oficina48.application.usecase.ordemservico.RecusarOrcamentoOrdemServicoUseCase;
import br.com.oficina48.domain.enums.MotivoErroBilling;
import br.com.oficina48.infrastructure.messaging.event.OrcamentoReprovadoEvent;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class OrcamentoReprovadoConsumerTest {

    @Test
    void deveDelegarEventoAoUseCase() {
        RecusarOrcamentoOrdemServicoUseCase useCase = mock(RecusarOrcamentoOrdemServicoUseCase.class);
        OrcamentoReprovadoConsumer consumer = new OrcamentoReprovadoConsumer(useCase);

        OrcamentoReprovadoEvent evento = new OrcamentoReprovadoEvent(
                10L,
                "saga-1",
                MotivoErroBilling.ORCAMENTO_REJEITADO_PELO_CLIENTE
        );

        consumer.receber(evento);

        verify(useCase).executar(evento);
    }
}
