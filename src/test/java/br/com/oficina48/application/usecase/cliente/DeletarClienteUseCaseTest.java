package br.com.oficina48.application.usecase.cliente;

import br.com.oficina48.domain.model.Cliente;
import br.com.oficina48.domain.repository.ClienteRepository;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class DeletarClienteUseCaseTest {

    @Test
    void deveBuscarEDeletarCliente() {
        ClienteRepository repository = mock(ClienteRepository.class);
        BuscarClientePorIdUseCase buscar = mock(BuscarClientePorIdUseCase.class);
        DeletarClienteUseCase useCase = new DeletarClienteUseCase(repository, buscar);
        when(buscar.executar(1L)).thenReturn(new Cliente());

        useCase.executar(1L);

        verify(buscar).executar(1L);
        verify(repository).deletar(1L);
    }
}
