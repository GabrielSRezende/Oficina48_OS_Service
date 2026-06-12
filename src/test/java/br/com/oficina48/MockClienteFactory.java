package br.com.oficina48;

import br.com.oficina48.domain.model.Cliente;

public class MockClienteFactory {

    public Cliente mockCliente() {
        return new Cliente("Cliente 1", "85041506310", "11999999999");
    }

}
