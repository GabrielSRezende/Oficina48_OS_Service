package br.com.oficina48.application.usecase.usuario;

import br.com.oficina48.application.usecase.perfil.BuscarPerfilPorIdUseCase;
import br.com.oficina48.domain.model.Perfil;
import br.com.oficina48.domain.model.Usuario;
import br.com.oficina48.domain.repository.UsuarioRepository;
import br.com.oficina48.infrastructure.exception.BusinessException;
import br.com.oficina48.infrastructure.exception.EntityAlreadyExistsException;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class CriarUsuarioUseCaseTest {

    @Test
    void deveCriarUsuario() {
        UsuarioRepository repository = mock(UsuarioRepository.class);
        BuscarPerfilPorIdUseCase buscarPerfil = mock(BuscarPerfilPorIdUseCase.class);
        PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);
        CriarUsuarioUseCase useCase = new CriarUsuarioUseCase(repository, buscarPerfil, passwordEncoder);

        Usuario usuario = new Usuario("Nome", "a@b.com", "123");
        Perfil perfil = new Perfil("ADMIN");
        when(repository.buscarPorEmail("a@b.com")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("123")).thenReturn("encoded");
        when(buscarPerfil.executar(1L)).thenReturn(perfil);
        when(repository.salvar(usuario)).thenReturn(usuario);

        Usuario resultado = useCase.executar(usuario, Set.of(1L));

        assertEquals("encoded", resultado.getSenha());
        assertEquals(1, resultado.getPerfis().size());
    }

    @Test
    void deveLancarQuandoEmailJaExiste() {
        UsuarioRepository repository = mock(UsuarioRepository.class);
        BuscarPerfilPorIdUseCase buscarPerfil = mock(BuscarPerfilPorIdUseCase.class);
        PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);
        CriarUsuarioUseCase useCase = new CriarUsuarioUseCase(repository, buscarPerfil, passwordEncoder);
        Usuario usuario = new Usuario("Nome", "a@b.com", "123");
        when(repository.buscarPorEmail("a@b.com")).thenReturn(Optional.of(new Usuario()));

        Set<Long> perfis = Set.of(1L);
        assertThrows(EntityAlreadyExistsException.class, () -> useCase.executar(usuario, perfis));
    }

    @Test
    void deveLancarQuandoNaoHaPerfis() {
        UsuarioRepository repository = mock(UsuarioRepository.class);
        BuscarPerfilPorIdUseCase buscarPerfil = mock(BuscarPerfilPorIdUseCase.class);
        PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);
        CriarUsuarioUseCase useCase = new CriarUsuarioUseCase(repository, buscarPerfil, passwordEncoder);
        Usuario usuario = new Usuario("Nome", "a@b.com", "123");
        when(repository.buscarPorEmail("a@b.com")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("123")).thenReturn("encoded");

        Set<Long> perfisVazios = Set.of();
        assertThrows(BusinessException.class, () -> useCase.executar(usuario, perfisVazios));
    }
}
