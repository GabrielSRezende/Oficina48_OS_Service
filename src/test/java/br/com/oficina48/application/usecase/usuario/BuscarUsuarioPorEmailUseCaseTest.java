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

class BuscarUsuarioPorEmailUseCaseTest {

    @Test
    void deveBuscarPorEmail() {
        UsuarioRepository repository = mock(UsuarioRepository.class);
        BuscarUsuarioPorEmailUseCase useCase = new BuscarUsuarioPorEmailUseCase(repository);
        Usuario usuario = new Usuario();
        when(repository.buscarPorEmail("a@b.com")).thenReturn(Optional.of(usuario));

        assertSame(usuario, useCase.executar("a@b.com"));
    }

    @Test
    void deveLancarQuandoNaoEncontrado() {
        UsuarioRepository repository = mock(UsuarioRepository.class);
        BuscarUsuarioPorEmailUseCase useCase = new BuscarUsuarioPorEmailUseCase(repository);
        when(repository.buscarPorEmail("a@b.com")).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> useCase.executar("a@b.com"));
    }
}
