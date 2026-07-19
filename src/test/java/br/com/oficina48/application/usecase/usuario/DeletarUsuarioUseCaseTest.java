package br.com.oficina48.application.usecase.usuario;

import br.com.oficina48.domain.model.Usuario;
import br.com.oficina48.domain.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class DeletarUsuarioUseCaseTest {

    @Test
    void deveBuscarEDeletar() {
        UsuarioRepository repository = mock(UsuarioRepository.class);
        BuscarUsuarioPorIdUseCase buscar = mock(BuscarUsuarioPorIdUseCase.class);
        DeletarUsuarioUseCase useCase = new DeletarUsuarioUseCase(repository, buscar);
        when(buscar.executar(1L)).thenReturn(new Usuario());

        useCase.executar(1L);

        verify(buscar).executar(1L);
        verify(repository).deletar(1L);
    }
}
