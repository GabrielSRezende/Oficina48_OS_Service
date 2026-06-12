package br.com.oficina48;

import br.com.oficina48.domain.model.Peca;

import java.math.BigDecimal;

public class MockPecaFactory {

    public Peca mockPeca() {
        return new Peca("Nome Peça", "Codigo Fabricante Peça", new BigDecimal(10.00), 10);
    }

}
