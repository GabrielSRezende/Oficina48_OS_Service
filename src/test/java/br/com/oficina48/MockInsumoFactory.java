package br.com.oficina48;

import br.com.oficina48.domain.model.Insumo;

import java.math.BigDecimal;

public class MockInsumoFactory {

    public Insumo mockInsumo() {
        return new Insumo("Insumo 1", "Unidade Insumo 1", new BigDecimal(10.00), new BigDecimal(10));
    }

}
