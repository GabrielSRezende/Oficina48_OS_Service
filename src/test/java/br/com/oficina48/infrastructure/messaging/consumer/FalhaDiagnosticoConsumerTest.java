package br.com.oficina48.infrastructure.messaging.consumer;

import br.com.oficina48.application.usecase.ordemservico.TratarFalhaExecutionUseCase;
import br.com.oficina48.domain.enums.StatusOrdemServico;
import br.com.oficina48.infrastructure.messaging.event.FalhaConsumerEvent;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class FalhaDiagnosticoConsumerTest {

    @Test
    void deveDelegarEventoAoUseCase() {
        TratarFalhaExecutionUseCase useCase = mock(TratarFalhaExecutionUseCase.class);
        FalhaDiagnosticoConsumer consumer = new FalhaDiagnosticoConsumer(useCase);

        FalhaConsumerEvent evento = new FalhaConsumerEvent(
                "saga-1",
                LocalDateTime.now(),
                10L,
                StatusOrdemServico.EM_EXECUCAO,
                "EQUIPAMENTO_DIAGNOSTICO_OFFLINE"
        );

        consumer.receber(evento);

        verify(useCase).executar(evento);
    }
}
