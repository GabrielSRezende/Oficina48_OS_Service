package br.com.oficina48.application.usecase.usuario;

import br.com.oficina48.domain.model.Usuario;
import br.com.oficina48.domain.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ListarUsuariosUseCaseTest {

    @Test
    void deveListarUsuarios() {
        UsuarioRepository repository = mock(UsuarioRepository.class);
        ListarUsuariosUseCase useCase = new ListarUsuariosUseCase(repository);
        List<Usuario> usuarios = List.of(new Usuario(), new Usuario());
        when(repository.listarTodos()).thenReturn(usuarios);

        assertEquals(usuarios, useCase.executar());
    }
}
