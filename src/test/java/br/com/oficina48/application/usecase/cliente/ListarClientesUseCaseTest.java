package br.com.oficina48.application.usecase.cliente;

import br.com.oficina48.domain.model.Cliente;
import br.com.oficina48.domain.repository.ClienteRepository;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ListarClientesUseCaseTest {

    @Test
    void deveListarClientes() {
        ClienteRepository repository = mock(ClienteRepository.class);
        ListarClientesUseCase useCase = new ListarClientesUseCase(repository);
        List<Cliente> clientes = List.of(new Cliente(), new Cliente());
        when(repository.listarTodos()).thenReturn(clientes);

        assertEquals(clientes, useCase.executar());
    }
}
