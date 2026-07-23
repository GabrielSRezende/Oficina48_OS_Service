package br.com.oficina48.infrastructure.messaging.consumer;

import br.com.oficina48.application.usecase.ordemservico.FinalizarOrdemServicoUseCase;
import br.com.oficina48.infrastructure.messaging.event.ExecucaoFinalizadaEvent;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class ExecucaoFinalizadaConsumerTest {

    @Test
    void deveDelegarEventoAoUseCase() {
        FinalizarOrdemServicoUseCase useCase = mock(FinalizarOrdemServicoUseCase.class);
        ExecucaoFinalizadaConsumer consumer = new ExecucaoFinalizadaConsumer(useCase);

        ExecucaoFinalizadaEvent evento = new ExecucaoFinalizadaEvent(
                "saga-1",
                "evt-1",
                LocalDateTime.now(),
                10L
        );

        consumer.receber(evento);

        verify(useCase).executar(evento);
    }
}
