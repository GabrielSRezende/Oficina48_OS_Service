package br.com.oficina48.infrastructure.messaging.consumer;

import br.com.oficina48.application.usecase.ordemservico.FinalizarDiagnosticoOrdemServicoUseCase;
import br.com.oficina48.infrastructure.messaging.event.DiagnosticoFinalizadoEvent;
import br.com.oficina48.infrastructure.messaging.event.DiagnosticoItemEvent;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class DiagnosticoFinalizadoConsumerTest {

    @Test
    void deveDelegarEventoAoUseCase() {
        FinalizarDiagnosticoOrdemServicoUseCase useCase = mock(FinalizarDiagnosticoOrdemServicoUseCase.class);
        DiagnosticoFinalizadoConsumer consumer = new DiagnosticoFinalizadoConsumer(useCase);

        DiagnosticoFinalizadoEvent evento = new DiagnosticoFinalizadoEvent(
                "saga-1",
                "evt-1",
                LocalDateTime.now(),
                10L,
                20L,
                "ABC1234",
                "Modelo X",
                List.of(new DiagnosticoItemEvent("1", "Insumo", new BigDecimal("10.00"), 1)),
                List.of(new DiagnosticoItemEvent("2", "Peca", new BigDecimal("20.00"), 1)),
                List.of(new DiagnosticoItemEvent("3", "Servico", new BigDecimal("30.00"), 1))
        );

        consumer.receber(evento);

        verify(useCase).executar(evento);
    }
}
