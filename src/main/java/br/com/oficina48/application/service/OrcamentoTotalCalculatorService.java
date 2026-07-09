package br.com.oficina48.application.service;

import br.com.oficina48.infrastructure.messaging.event.DiagnosticoItemEvent;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class OrcamentoTotalCalculatorService {

    public BigDecimal calcular(
            List<DiagnosticoItemEvent> insumos,
            List<DiagnosticoItemEvent> pecas,
            List<DiagnosticoItemEvent> servicos
    ) {
        return somaLista(insumos)
                .add(somaLista(pecas))
                .add(somaLista(servicos));
    }

    private BigDecimal somaLista(List<DiagnosticoItemEvent> itens) {
        if (itens == null || itens.isEmpty()) {
            return BigDecimal.ZERO;
        }

        return itens.stream()
                .filter(item -> item.preco() != null)
                .map(item -> item.preco().multiply(BigDecimal.valueOf(item.quantidade() == null ? 1 : item.quantidade())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
