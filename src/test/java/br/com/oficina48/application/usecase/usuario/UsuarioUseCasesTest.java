package br.com.oficina48.application.usecase.usuario;

import br.com.oficina48.TestFixtures;
import br.com.oficina48.application.usecase.perfil.BuscarPerfilPorIdUseCase;
import br.com.oficina48.domain.model.Perfil;
import br.com.oficina48.domain.model.Usuario;
import br.com.oficina48.domain.repository.UsuarioRepository;
import br.com.oficina48.infrastructure.exception.BusinessException;
import br.com.oficina48.infrastructure.exception.EntityAlreadyExistsException;
import br.com.oficina48.infrastructure.exception.EntityNotFoundException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UsuarioUseCasesTest {

    @Mock
    private UsuarioRepository repository;

    @Mock
    private BuscarUsuarioPorIdUseCase buscarUsuarioPorIdUseCase;

    @Mock
    private BuscarPerfilPorIdUseCase buscarPerfilPorIdUseCase;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Test
    @DisplayName("Deve buscar usuario por id")
    void deveBuscarUsuarioPorId() {
        Usuario usuario = TestFixtures.usuario(1L);
        BuscarUsuarioPorIdUseCase useCase = new BuscarUsuarioPorIdUseCase(repository);

        when(repository.buscarPorId(1L)).thenReturn(Optional.of(usuario));

        Usuario resultado = useCase.executar(1L);

        assertSame(usuario, resultado);
    }

    @Test
    @DisplayName("Deve lancar excecao ao buscar usuario por id inexistente")
    void deveLancarExcecaoAoBuscarUsuarioPorIdInexistente() {
        BuscarUsuarioPorIdUseCase useCase = new BuscarUsuarioPorIdUseCase(repository);

        when(repository.buscarPorId(1L)).thenReturn(Optional.empty());

        EntityNotFoundException exception = assertThrows(
                EntityNotFoundException.class,
                () -> useCase.executar(1L)
        );

        assertEquals("Usuário com id [1] não encontrado", exception.getMessage());
    }

    @Test
    @DisplayName("Deve buscar usuario por email")
    void deveBuscarUsuarioPorEmail() {
        Usuario usuario = TestFixtures.usuario(1L);
        BuscarUsuarioPorEmailUseCase useCase = new BuscarUsuarioPorEmailUseCase(repository);

        when(repository.buscarPorEmail(usuario.getEmail())).thenReturn(Optional.of(usuario));

        Usuario resultado = useCase.executar(usuario.getEmail());

        assertSame(usuario, resultado);
    }

    @Test
    @DisplayName("Deve lancar excecao ao buscar usuario por email inexistente")
    void deveLancarExcecaoAoBuscarUsuarioPorEmailInexistente() {
        BuscarUsuarioPorEmailUseCase useCase = new BuscarUsuarioPorEmailUseCase(repository);

        when(repository.buscarPorEmail("nao@existe.com")).thenReturn(Optional.empty());

        EntityNotFoundException exception = assertThrows(
                EntityNotFoundException.class,
                () -> useCase.executar("nao@existe.com")
        );

        assertEquals("Usuário com email [nao@existe.com] não encontrado", exception.getMessage());
    }

    @Test
    @DisplayName("Deve criar usuario com senha criptografada e perfis")
    void deveCriarUsuarioComSenhaCriptografadaEPerfis() {
        Usuario usuario = TestFixtures.usuario(1L);
        Perfil admin = TestFixtures.perfil(1L, "ADMIN");
        Perfil cliente = TestFixtures.perfil(2L, "CLIENTE");
        CriarUsuarioUseCase useCase = new CriarUsuarioUseCase(repository, buscarPerfilPorIdUseCase, passwordEncoder);

        when(repository.buscarPorEmail(usuario.getEmail())).thenReturn(Optional.empty());
        when(passwordEncoder.encode("senha123")).thenReturn("senha-criptografada");
        when(buscarPerfilPorIdUseCase.executar(1L)).thenReturn(admin);
        when(buscarPerfilPorIdUseCase.executar(2L)).thenReturn(cliente);
        when(repository.salvar(any(Usuario.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Usuario resultado = useCase.executar(usuario, Set.of(1L, 2L));

        assertEquals("senha-criptografada", resultado.getSenha());
        assertEquals(2, resultado.getPerfis().size());
        verify(repository).salvar(usuario);
    }

    @Test
    @DisplayName("Deve lancar excecao ao criar usuario sem perfis")
    void deveLancarExcecaoAoCriarUsuarioSemPerfis() {
        Usuario usuario = TestFixtures.usuario(1L);
        CriarUsuarioUseCase useCase = new CriarUsuarioUseCase(repository, buscarPerfilPorIdUseCase, passwordEncoder);

        when(repository.buscarPorEmail(usuario.getEmail())).thenReturn(Optional.empty());
        when(passwordEncoder.encode("senha123")).thenReturn("senha-criptografada");

        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> useCase.executar(usuario, Set.of())
        );

        assertEquals("Usuário deve possuir ao menos um perfil.", exception.getMessage());
        verify(repository, never()).salvar(any(Usuario.class));
    }

    @Test
    @DisplayName("Deve lancar excecao ao criar usuario com email duplicado")
    void deveLancarExcecaoAoCriarUsuarioComEmailDuplicado() {
        Usuario usuario = TestFixtures.usuario(1L);
        CriarUsuarioUseCase useCase = new CriarUsuarioUseCase(repository, buscarPerfilPorIdUseCase, passwordEncoder);

        when(repository.buscarPorEmail(usuario.getEmail())).thenReturn(Optional.of(TestFixtures.usuario(2L)));

        EntityAlreadyExistsException exception = assertThrows(
                EntityAlreadyExistsException.class,
                () -> useCase.executar(usuario, Set.of(1L))
        );

        assertEquals("Já existe usuário com email [usuario1@teste.com].", exception.getMessage());
        verify(repository, never()).salvar(any(Usuario.class));
    }

    @Test
    @DisplayName("Deve atualizar usuario e substituir perfis")
    void deveAtualizarUsuarioESubstituirPerfis() {
        Usuario usuario = TestFixtures.usuario(1L);
        usuario.adicionarPerfil(TestFixtures.perfil(99L, "ANTIGO"));
        Perfil admin = TestFixtures.perfil(1L, "ADMIN");
        AtualizarUsuarioUseCase useCase = new AtualizarUsuarioUseCase(repository, buscarUsuarioPorIdUseCase, buscarPerfilPorIdUseCase);

        when(buscarUsuarioPorIdUseCase.executar(1L)).thenReturn(usuario);
        when(repository.buscarPorEmail("novo@teste.com")).thenReturn(Optional.empty());
        when(buscarPerfilPorIdUseCase.executar(1L)).thenReturn(admin);
        when(repository.salvar(usuario)).thenReturn(usuario);

        Usuario resultado = useCase.executar(1L, new Usuario("Novo Nome", "novo@teste.com", "x"), Set.of(1L));

        assertSame(usuario, resultado);
        assertEquals("Novo Nome", resultado.getNome());
        assertEquals("novo@teste.com", resultado.getEmail());
        assertEquals(1, resultado.getPerfis().size());
        verify(repository).salvar(usuario);
    }

    @Test
    @DisplayName("Deve lancar excecao ao atualizar usuario sem perfis")
    void deveLancarExcecaoAoAtualizarUsuarioSemPerfis() {
        Usuario usuario = TestFixtures.usuario(1L);
        AtualizarUsuarioUseCase useCase = new AtualizarUsuarioUseCase(repository, buscarUsuarioPorIdUseCase, buscarPerfilPorIdUseCase);

        when(buscarUsuarioPorIdUseCase.executar(1L)).thenReturn(usuario);
        when(repository.buscarPorEmail("novo@teste.com")).thenReturn(Optional.empty());

        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> useCase.executar(1L, new Usuario("Novo Nome", "novo@teste.com", "x"), Set.of())
        );

        assertEquals("Usuário deve possuir ao menos um perfil.", exception.getMessage());
        verify(repository, never()).salvar(usuario);
    }

    @Test
    @DisplayName("Deve lancar excecao ao atualizar usuario com email duplicado")
    void deveLancarExcecaoAoAtualizarUsuarioComEmailDuplicado() {
        Usuario usuario = TestFixtures.usuario(1L);
        Usuario usuarioExistente = TestFixtures.usuario(2L);
        AtualizarUsuarioUseCase useCase = new AtualizarUsuarioUseCase(repository, buscarUsuarioPorIdUseCase, buscarPerfilPorIdUseCase);

        when(buscarUsuarioPorIdUseCase.executar(1L)).thenReturn(usuario);
        when(repository.buscarPorEmail(usuarioExistente.getEmail())).thenReturn(Optional.of(usuarioExistente));

        EntityAlreadyExistsException exception = assertThrows(
                EntityAlreadyExistsException.class,
                () -> useCase.executar(1L, new Usuario("Novo Nome", usuarioExistente.getEmail(), "x"), Set.of(1L))
        );

        assertEquals("Já existe usuário com email [usuario2@teste.com].", exception.getMessage());
        verify(repository, never()).salvar(usuario);
    }

    @Test
    @DisplayName("Deve listar usuarios")
    void deveListarUsuarios() {
        List<Usuario> usuarios = List.of(TestFixtures.usuario(1L), TestFixtures.usuario(2L));
        ListarUsuariosUseCase useCase = new ListarUsuariosUseCase(repository);

        when(repository.listarTodos()).thenReturn(usuarios);

        List<Usuario> resultado = useCase.executar();

        assertSame(usuarios, resultado);
        assertEquals(2, resultado.size());
    }

    @Test
    @DisplayName("Deve deletar usuario existente")
    void deveDeletarUsuarioExistente() {
        DeletarUsuarioUseCase useCase = new DeletarUsuarioUseCase(repository, buscarUsuarioPorIdUseCase);
        Usuario usuario = TestFixtures.usuario(1L);

        when(buscarUsuarioPorIdUseCase.executar(1L)).thenReturn(usuario);

        useCase.executar(1L);

        verify(buscarUsuarioPorIdUseCase).executar(1L);
        verify(repository).deletar(1L);
    }
}
