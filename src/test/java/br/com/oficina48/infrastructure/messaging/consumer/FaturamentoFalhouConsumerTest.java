package br.com.oficina48.infrastructure.messaging.consumer;

import br.com.oficina48.application.usecase.ordemservico.ReverterFinalizacaoPorFalhaFaturamentoUseCase;
import br.com.oficina48.infrastructure.messaging.event.FaturamentoFalhouEvent;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class FaturamentoFalhouConsumerTest {

    @Test
    void deveDelegarEventoAoUseCase() {
        ReverterFinalizacaoPorFalhaFaturamentoUseCase useCase =
                mock(ReverterFinalizacaoPorFalhaFaturamentoUseCase.class);
        FaturamentoFalhouConsumer consumer = new FaturamentoFalhouConsumer(useCase);

        FaturamentoFalhouEvent evento = new FaturamentoFalhouEvent(
                10L,
                "saga-1",
                "falha",
                BigDecimal.TEN
        );

        consumer.receber(evento);

        verify(useCase).executar(evento);
    }
}
