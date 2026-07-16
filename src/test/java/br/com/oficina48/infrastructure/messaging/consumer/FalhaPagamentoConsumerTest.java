package br.com.oficina48.infrastructure.messaging.consumer;

import br.com.oficina48.application.usecase.ordemservico.ReverterFinalizacaoPorFalhaFaturamentoUseCase;
import br.com.oficina48.infrastructure.messaging.event.FalhaPagamentoEvent;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class FalhaPagamentoConsumerTest {

    @Test
    void deveDelegarEventoAoUseCase() {
        ReverterFinalizacaoPorFalhaFaturamentoUseCase useCase =
                mock(ReverterFinalizacaoPorFalhaFaturamentoUseCase.class);
        FalhaPagamentoConsumer consumer = new FalhaPagamentoConsumer(useCase);

        FalhaPagamentoEvent evento = new FalhaPagamentoEvent(
                10L,
                "saga-1",
                BigDecimal.TEN,
                "MRCPAGO",
                "MP_API_EXCEPTION",
                "falha"
        );

        consumer.receber(evento);

        verify(useCase).executar(evento);
    }
}
