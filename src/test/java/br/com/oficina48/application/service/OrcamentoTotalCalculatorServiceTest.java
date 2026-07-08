package br.com.oficina48.application.service;

import br.com.oficina48.infrastructure.messaging.event.DiagnosticoItemEvent;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class OrcamentoTotalCalculatorServiceTest {

    @Test
    void deveSomarListasDeItens() {
        OrcamentoTotalCalculatorService service = new OrcamentoTotalCalculatorService();

        BigDecimal total = service.calcular(
                List.of(
                        new DiagnosticoItemEvent("1", "Insumo 1", new BigDecimal("10.50")),
                        new DiagnosticoItemEvent("2", "Insumo 2", new BigDecimal("4.50"))
                ),
                List.of(new DiagnosticoItemEvent("3", "Peca 1", new BigDecimal("20.00"))),
                List.of(new DiagnosticoItemEvent("4", "Servico 1", new BigDecimal("15.25")))
        );

        assertEquals(new BigDecimal("50.25"), total);
    }

    @Test
    void deveRetornarZeroQuandoNaoHouverItens() {
        OrcamentoTotalCalculatorService service = new OrcamentoTotalCalculatorService();

        BigDecimal total = service.calcular(null, List.of(), null);

        assertEquals(BigDecimal.ZERO, total);
    }
}
