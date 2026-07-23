package br.com.oficina48.infrastructure.messaging.consumer;

import br.com.oficina48.application.usecase.ordemservico.AprovarOrcamentoOdemServicoUseCase;
import br.com.oficina48.infrastructure.messaging.event.OrcamentoAprovadoEvent;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class OrcamentoAprovadoConsumerTest {

    @Test
    void deveDelegarEventoAoUseCase() {
        AprovarOrcamentoOdemServicoUseCase useCase = mock(AprovarOrcamentoOdemServicoUseCase.class);
        OrcamentoAprovadoConsumer consumer = new OrcamentoAprovadoConsumer(useCase);

        OrcamentoAprovadoEvent evento = new OrcamentoAprovadoEvent(
                "saga-1",
                "evt-1",
                LocalDateTime.now(),
                10L
        );

        consumer.receber(evento);

        verify(useCase).executar(evento);
    }
}
