package br.com.oficina48.application.usecase.cliente;

import br.com.oficina48.domain.model.Cliente;
import br.com.oficina48.domain.repository.ClienteRepository;
import br.com.oficina48.infrastructure.exception.EntityNotFoundException;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class BuscarClientePorIdUseCaseTest {

    @Test
    void deveRetornarClienteQuandoEncontrado() {
        ClienteRepository repository = mock(ClienteRepository.class);
        BuscarClientePorIdUseCase useCase = new BuscarClientePorIdUseCase(repository);
        Cliente cliente = new Cliente();
        when(repository.buscarPorId(1L)).thenReturn(Optional.of(cliente));

        assertSame(cliente, useCase.executar(1L));
    }

    @Test
    void deveLancarQuandoNaoEncontrado() {
        ClienteRepository repository = mock(ClienteRepository.class);
        BuscarClientePorIdUseCase useCase = new BuscarClientePorIdUseCase(repository);
        when(repository.buscarPorId(1L)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> useCase.executar(1L));
    }
}
