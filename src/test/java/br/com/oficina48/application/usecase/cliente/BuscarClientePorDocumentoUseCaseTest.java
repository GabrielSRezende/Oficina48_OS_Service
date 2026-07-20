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

class BuscarClientePorDocumentoUseCaseTest {

    @Test
    void deveRetornarClienteQuandoEncontrado() {
        ClienteRepository repository = mock(ClienteRepository.class);
        BuscarClientePorDocumentoUseCase useCase = new BuscarClientePorDocumentoUseCase(repository);
        Cliente cliente = new Cliente();
        when(repository.buscarPorDocumento("52998224725")).thenReturn(Optional.of(cliente));

        assertSame(cliente, useCase.executar("52998224725"));
    }

    @Test
    void deveLancarQuandoNaoEncontrado() {
        ClienteRepository repository = mock(ClienteRepository.class);
        BuscarClientePorDocumentoUseCase useCase = new BuscarClientePorDocumentoUseCase(repository);
        when(repository.buscarPorDocumento("52998224725")).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> useCase.executar("52998224725"));
    }
}
