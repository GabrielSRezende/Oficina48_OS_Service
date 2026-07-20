package br.com.oficina48.application.usecase.cliente;

import br.com.oficina48.domain.model.Cliente;
import br.com.oficina48.domain.model.Usuario;
import br.com.oficina48.domain.repository.ClienteRepository;
import br.com.oficina48.infrastructure.exception.BusinessException;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ValidarClientesComMesmoUsuarioUseCaseTest {

    @Test
    void deveLancarQuandoUsuarioJaVinculado() {
        ClienteRepository repository = mock(ClienteRepository.class);
        ValidarClientesComMesmoUsuarioUseCase useCase = new ValidarClientesComMesmoUsuarioUseCase(repository);
        Cliente cliente = new Cliente();
        cliente.setUsuario(new Usuario(1L));
        when(repository.listarTodos()).thenReturn(List.of(cliente));

        assertThrows(BusinessException.class, () -> useCase.executar(1L));
    }

    @Test
    void naoDeveLancarQuandoUsuarioNaoVinculado() {
        ClienteRepository repository = mock(ClienteRepository.class);
        ValidarClientesComMesmoUsuarioUseCase useCase = new ValidarClientesComMesmoUsuarioUseCase(repository);
        when(repository.listarTodos()).thenReturn(List.of(new Cliente()));

        assertDoesNotThrow(() -> useCase.executar(1L));
    }
}
