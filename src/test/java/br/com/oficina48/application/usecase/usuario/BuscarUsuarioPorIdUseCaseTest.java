package br.com.oficina48.application.usecase.usuario;

import br.com.oficina48.domain.model.Usuario;
import br.com.oficina48.domain.repository.UsuarioRepository;
import br.com.oficina48.infrastructure.exception.EntityNotFoundException;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class BuscarUsuarioPorIdUseCaseTest {

    @Test
    void deveBuscarPorId() {
        UsuarioRepository repository = mock(UsuarioRepository.class);
        BuscarUsuarioPorIdUseCase useCase = new BuscarUsuarioPorIdUseCase(repository);
        Usuario usuario = new Usuario();
        when(repository.buscarPorId(1L)).thenReturn(Optional.of(usuario));

        assertSame(usuario, useCase.executar(1L));
    }

    @Test
    void deveLancarQuandoNaoEncontrado() {
        UsuarioRepository repository = mock(UsuarioRepository.class);
        BuscarUsuarioPorIdUseCase useCase = new BuscarUsuarioPorIdUseCase(repository);
        when(repository.buscarPorId(1L)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> useCase.executar(1L));
    }
}
