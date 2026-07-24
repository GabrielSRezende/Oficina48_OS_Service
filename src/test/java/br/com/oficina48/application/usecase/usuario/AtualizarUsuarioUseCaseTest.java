package br.com.oficina48.application.usecase.usuario;

import br.com.oficina48.application.usecase.perfil.BuscarPerfilPorIdUseCase;
import br.com.oficina48.domain.model.Perfil;
import br.com.oficina48.domain.model.Usuario;
import br.com.oficina48.domain.repository.UsuarioRepository;
import br.com.oficina48.infrastructure.exception.BusinessException;
import br.com.oficina48.infrastructure.exception.EntityAlreadyExistsException;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AtualizarUsuarioUseCaseTest {

    @Test
    void deveAtualizarUsuario() {
        UsuarioRepository repository = mock(UsuarioRepository.class);
        BuscarUsuarioPorIdUseCase buscarUsuario = mock(BuscarUsuarioPorIdUseCase.class);
        BuscarPerfilPorIdUseCase buscarPerfil = mock(BuscarPerfilPorIdUseCase.class);
        AtualizarUsuarioUseCase useCase = new AtualizarUsuarioUseCase(repository, buscarUsuario, buscarPerfil);

        Usuario atual = new Usuario(1L, "Antigo", "antigo@a.com", "123", true, null);
        when(buscarUsuario.executar(1L)).thenReturn(atual);
        when(repository.buscarPorEmail("novo@a.com")).thenReturn(Optional.empty());
        when(buscarPerfil.executar(10L)).thenReturn(new Perfil("ADMIN"));
        when(repository.salvar(atual)).thenReturn(atual);

        Usuario entrada = new Usuario("Novo", "novo@a.com", "123");
        Usuario resultado = useCase.executar(1L, entrada, Set.of(10L));

        assertEquals("Novo", resultado.getNome());
        assertEquals("novo@a.com", resultado.getEmail());
        assertEquals(1, resultado.getPerfis().size());
    }

    @Test
    void deveLancarQuandoEmailJaPertenceAOutroUsuario() {
        UsuarioRepository repository = mock(UsuarioRepository.class);
        BuscarUsuarioPorIdUseCase buscarUsuario = mock(BuscarUsuarioPorIdUseCase.class);
        BuscarPerfilPorIdUseCase buscarPerfil = mock(BuscarPerfilPorIdUseCase.class);
        AtualizarUsuarioUseCase useCase = new AtualizarUsuarioUseCase(repository, buscarUsuario, buscarPerfil);

        when(buscarUsuario.executar(1L)).thenReturn(new Usuario(1L, "A", "a@a.com", "1", true, null));
        when(repository.buscarPorEmail("x@a.com")).thenReturn(Optional.of(new Usuario(2L, "B", "x@a.com", "1", true, null)));

        Usuario usuario = new Usuario("Novo", "x@a.com", "1");
        Set<Long> perfis = Set.of(1L);
        assertThrows(EntityAlreadyExistsException.class, () -> useCase.executar(1L, usuario, perfis));
    }

    @Test
    void deveLancarQuandoNaoHaPerfis() {
        UsuarioRepository repository = mock(UsuarioRepository.class);
        BuscarUsuarioPorIdUseCase buscarUsuario = mock(BuscarUsuarioPorIdUseCase.class);
        BuscarPerfilPorIdUseCase buscarPerfil = mock(BuscarPerfilPorIdUseCase.class);
        AtualizarUsuarioUseCase useCase = new AtualizarUsuarioUseCase(repository, buscarUsuario, buscarPerfil);

        when(buscarUsuario.executar(1L)).thenReturn(new Usuario(1L, "A", "a@a.com", "1", true, null));
        when(repository.buscarPorEmail("x@a.com")).thenReturn(Optional.empty());

        Usuario usuario = new Usuario("Novo", "x@a.com", "1");
        Set<Long> perfisVazios = Set.of();
        assertThrows(BusinessException.class, () -> useCase.executar(1L, usuario, perfisVazios));
    }
}
