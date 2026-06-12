package br.com.oficina48.application.usecase.cliente;

import br.com.oficina48.domain.model.Cliente;
import br.com.oficina48.domain.model.Usuario;
import br.com.oficina48.domain.repository.ClienteRepository;
import br.com.oficina48.domain.repository.UsuarioRepository;
import br.com.oficina48.infrastructure.exception.BusinessException;
import br.com.oficina48.infrastructure.exception.EntityAlreadyExistsException;
import br.com.oficina48.infrastructure.exception.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CriarClienteUseCaseTest {

    @Mock
    private ClienteRepository repository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private ValidarClientesComMesmoUsuarioUseCase validarClientesComMesmoUsuarioUseCase;

    @InjectMocks
    private CriarClienteUseCase criarClienteUseCase;

    private Cliente cliente;
    private Usuario usuario;

    @BeforeEach
    void setUp() {
        usuario = new Usuario("João Teste", "joao@teste.com", "senha123");
        usuario.setId(1L);

        cliente = new Cliente("João da Silva", "70488722500", "11999999999");
        cliente.setUsuario(usuario);
    }

    @Test
    @DisplayName("Deve criar cliente com sucesso")
    void deveCriarClienteComSucesso() {
        when(repository.buscarPorDocumento(anyString())).thenReturn(Optional.empty());
        when(usuarioRepository.buscarPorId(1L)).thenReturn(Optional.of(usuario));
        doNothing().when(validarClientesComMesmoUsuarioUseCase).executar(1L);
        when(repository.salvar(any(Cliente.class))).thenAnswer(invocation -> {
            Cliente salvo = invocation.getArgument(0);
            salvo.setId(1L);
            return salvo;
        });

        Cliente resultado = criarClienteUseCase.executar(cliente);

        assertNotNull(resultado);
        assertEquals(1L, resultado.getId());
        assertEquals("João da Silva", resultado.getNome());
        assertEquals("70488722500", resultado.getDocumento());
        assertEquals("11999999999", resultado.getTelefone());
        assertEquals(usuario, resultado.getUsuario());

        verify(repository).buscarPorDocumento("70488722500");
        verify(usuarioRepository).buscarPorId(1L);
        verify(validarClientesComMesmoUsuarioUseCase).executar(1L);
        verify(repository).salvar(cliente);
    }

    @Test
    @DisplayName("Deve lançar exceção quando já existe cliente com mesmo documento")
    void deveLancarExcecaoClienteDocumentoDuplicado() {
        Cliente clienteExistente = new Cliente("Outro Nome", "70488722500", "11888888888");
        when(repository.buscarPorDocumento("70488722500")).thenReturn(Optional.of(clienteExistente));

        EntityAlreadyExistsException exception = assertThrows(EntityAlreadyExistsException.class, () -> {
            criarClienteUseCase.executar(cliente);
        });

        assertEquals("Já existe cliente com este documento", exception.getMessage());
        verify(repository).buscarPorDocumento("70488722500");
        verifyNoInteractions(usuarioRepository);
        verifyNoInteractions(validarClientesComMesmoUsuarioUseCase);
        verify(repository, times(1)).buscarPorDocumento("70488722500");
    }

    @Test
    @DisplayName("Deve lançar exceção quando usuário não existe")
    void deveLancarExcecaoUsuarioNaoExiste() {
        when(repository.buscarPorDocumento(anyString())).thenReturn(Optional.empty());
        when(usuarioRepository.buscarPorId(1L)).thenReturn(Optional.empty());

        EntityNotFoundException excecao = assertThrows(EntityNotFoundException.class, () -> {
            criarClienteUseCase.executar(cliente);
        });

        assertEquals("Usuário com id [1] não encontrado", excecao.getMessage());
        verify(repository).buscarPorDocumento("70488722500");
        verify(usuarioRepository).buscarPorId(1L);
        verifyNoInteractions(validarClientesComMesmoUsuarioUseCase);
        verify(repository, never()).salvar(any());
    }

    @Test
    @DisplayName("Deve lançar exceção quando validação de clientes com mesmo usuário falhar")
    void deveLancarExcecaoValidacaoMesmoUsuarioFalhar() {
        when(repository.buscarPorDocumento(anyString())).thenReturn(Optional.empty());
        when(usuarioRepository.buscarPorId(1L)).thenReturn(Optional.of(usuario));
        doThrow(new BusinessException("Usuário já possui cliente cadastrado"))
                .when(validarClientesComMesmoUsuarioUseCase).executar(1L);

        BusinessException excecao = assertThrows(BusinessException.class, () -> {
            criarClienteUseCase.executar(cliente);
        });

        assertEquals("Usuário já possui cliente cadastrado", excecao.getMessage());
        verify(repository).buscarPorDocumento("70488722500");
        verify(usuarioRepository).buscarPorId(1L);
        verify(validarClientesComMesmoUsuarioUseCase).executar(1L);
        verify(repository, never()).salvar(any());
    }

    @Test
    @DisplayName("Deve criar cliente sem telefone")
    void deveCriarClienteSemTelefone() {
        cliente.setTelefone(null);

        when(repository.buscarPorDocumento(anyString())).thenReturn(Optional.empty());
        when(usuarioRepository.buscarPorId(1L)).thenReturn(Optional.of(usuario));
        doNothing().when(validarClientesComMesmoUsuarioUseCase).executar(1L);
        when(repository.salvar(any(Cliente.class))).thenAnswer(invocation -> {
            Cliente salvo = invocation.getArgument(0);
            salvo.setId(1L);
            return salvo;
        });

        Cliente resultado = criarClienteUseCase.executar(cliente);

        assertNotNull(resultado);
        assertEquals(1L, resultado.getId());
        assertNull(resultado.getTelefone());
        verify(repository).salvar(cliente);
    }

    @Test
    @DisplayName("Deve criar cliente com telefone vazio")
    void deveCriarClienteComTelefoneVazio() {
        cliente.setTelefone("");

        when(repository.buscarPorDocumento(anyString())).thenReturn(Optional.empty());
        when(usuarioRepository.buscarPorId(1L)).thenReturn(Optional.of(usuario));
        doNothing().when(validarClientesComMesmoUsuarioUseCase).executar(1L);
        when(repository.salvar(any(Cliente.class))).thenAnswer(invocation -> {
            Cliente salvo = invocation.getArgument(0);
            salvo.setId(1L);
            return salvo;
        });

        Cliente resultado = criarClienteUseCase.executar(cliente);

        assertNotNull(resultado);
        assertEquals(1L, resultado.getId());
        assertEquals("", resultado.getTelefone());
        verify(repository).salvar(cliente);
    }
}
