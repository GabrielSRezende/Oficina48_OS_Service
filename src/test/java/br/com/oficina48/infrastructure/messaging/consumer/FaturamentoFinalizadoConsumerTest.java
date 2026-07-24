package br.com.oficina48.infrastructure.messaging.consumer;

import br.com.oficina48.application.usecase.ordemservico.EntregarOrdemServicoUseCase;
import br.com.oficina48.infrastructure.messaging.event.FaturamentoConcluidoEvent;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class FaturamentoFinalizadoConsumerTest {

    @Test
    void deveDelegarEventoAoUseCase() {
        EntregarOrdemServicoUseCase useCase = mock(EntregarOrdemServicoUseCase.class);
        FaturamentoFinalizadoConsumer consumer = new FaturamentoFinalizadoConsumer(useCase);

        FaturamentoConcluidoEvent evento = new FaturamentoConcluidoEvent(
                "saga-1",
                "evt-1",
                LocalDateTime.now(),
                10L
        );

        consumer.receber(evento);

        verify(useCase).executar(evento);
    }
}
