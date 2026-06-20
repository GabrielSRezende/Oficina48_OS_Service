package br.com.oficina48.application.usecase.cliente;

import br.com.oficina48.TestFixtures;
import br.com.oficina48.domain.model.Cliente;
import br.com.oficina48.domain.model.Usuario;
import br.com.oficina48.domain.repository.ClienteRepository;
import br.com.oficina48.domain.repository.UsuarioRepository;
import br.com.oficina48.infrastructure.exception.BusinessException;
import br.com.oficina48.infrastructure.exception.EntityNotFoundException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ClienteUseCasesAdditionalTest {

    @Mock
    private ClienteRepository clienteRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private BuscarClientePorIdUseCase buscarClientePorIdUseCase;

    @Mock
    private ValidarClientesComMesmoUsuarioUseCase validarClientesComMesmoUsuarioUseCase;

    @Test
    @DisplayName("Deve atualizar cliente e manter usuario quando nao houve troca")
    void deveAtualizarClienteSemTrocarUsuario() {
        Cliente clienteAtual = TestFixtures.cliente(1L, TestFixtures.usuario(10L));
        Cliente entrada = TestFixtures.cliente(99L, TestFixtures.usuario(10L));
        entrada.setNome("Cliente Atualizado");
        entrada.setTelefone("11888888888");

        AtualizarClienteUseCase useCase = new AtualizarClienteUseCase(
                clienteRepository,
                usuarioRepository,
                buscarClientePorIdUseCase,
                validarClientesComMesmoUsuarioUseCase
        );

        when(buscarClientePorIdUseCase.executar(1L)).thenReturn(clienteAtual);
        when(usuarioRepository.buscarPorId(10L)).thenReturn(Optional.of(clienteAtual.getUsuario()));
        when(clienteRepository.salvar(clienteAtual)).thenReturn(clienteAtual);

        Cliente resultado = useCase.executar(1L, entrada);

        assertSame(clienteAtual, resultado);
        assertEquals("Cliente Atualizado", resultado.getNome());
        assertEquals("11888888888", resultado.getTelefone());
        verify(buscarClientePorIdUseCase).executar(1L);
        verify(usuarioRepository).buscarPorId(10L);
        verify(validarClientesComMesmoUsuarioUseCase, never()).executar(10L);
        verify(clienteRepository).salvar(clienteAtual);
    }

    @Test
    @DisplayName("Deve atualizar cliente e validar quando usuario for trocado")
    void deveAtualizarClienteComTrocaDeUsuario() {
        Cliente clienteAtual = TestFixtures.cliente(1L, TestFixtures.usuario(10L));
        Usuario novoUsuario = TestFixtures.usuario(20L);
        Cliente entrada = TestFixtures.cliente(99L, novoUsuario);

        AtualizarClienteUseCase useCase = new AtualizarClienteUseCase(
                clienteRepository,
                usuarioRepository,
                buscarClientePorIdUseCase,
                validarClientesComMesmoUsuarioUseCase
        );

        when(buscarClientePorIdUseCase.executar(1L)).thenReturn(clienteAtual);
        when(usuarioRepository.buscarPorId(20L)).thenReturn(Optional.of(novoUsuario));
        when(clienteRepository.salvar(clienteAtual)).thenReturn(clienteAtual);

        Cliente resultado = useCase.executar(1L, entrada);

        assertSame(novoUsuario, resultado.getUsuario());
        verify(validarClientesComMesmoUsuarioUseCase).executar(20L);
        verify(clienteRepository).salvar(clienteAtual);
    }

    @Test
    @DisplayName("Deve lancar excecao ao atualizar cliente com usuario inexistente")
    void deveLancarExcecaoAoAtualizarClienteComUsuarioInexistente() {
        Cliente clienteAtual = TestFixtures.cliente(1L, TestFixtures.usuario(10L));
        Cliente entrada = TestFixtures.cliente(99L, TestFixtures.usuario(20L));
        AtualizarClienteUseCase useCase = new AtualizarClienteUseCase(
                clienteRepository,
                usuarioRepository,
                buscarClientePorIdUseCase,
                validarClientesComMesmoUsuarioUseCase
        );

        when(buscarClientePorIdUseCase.executar(1L)).thenReturn(clienteAtual);
        when(usuarioRepository.buscarPorId(20L)).thenReturn(Optional.empty());

        EntityNotFoundException exception = assertThrows(
                EntityNotFoundException.class,
                () -> useCase.executar(1L, entrada)
        );

        assertEquals("Usuário com id [20] não encontrado", exception.getMessage());
        verify(clienteRepository, never()).salvar(clienteAtual);
    }

    @Test
    @DisplayName("Deve buscar cliente por documento")
    void deveBuscarClientePorDocumento() {
        Cliente cliente = TestFixtures.cliente(1L, TestFixtures.usuario(10L));
        BuscarClientePorDocumentoUseCase useCase = new BuscarClientePorDocumentoUseCase(clienteRepository);

        when(clienteRepository.buscarPorDocumento("70488722500")).thenReturn(Optional.of(cliente));

        Cliente resultado = useCase.executar("70488722500");

        assertSame(cliente, resultado);
        verify(clienteRepository).buscarPorDocumento("70488722500");
    }

    @Test
    @DisplayName("Deve lancar excecao ao buscar cliente por documento inexistente")
    void deveLancarExcecaoAoBuscarClientePorDocumentoInexistente() {
        BuscarClientePorDocumentoUseCase useCase = new BuscarClientePorDocumentoUseCase(clienteRepository);

        when(clienteRepository.buscarPorDocumento("000")).thenReturn(Optional.empty());

        EntityNotFoundException exception = assertThrows(
                EntityNotFoundException.class,
                () -> useCase.executar("000")
        );

        assertEquals("Cliente com documento [000] não encontrado", exception.getMessage());
    }

    @Test
    @DisplayName("Deve buscar cliente por id")
    void deveBuscarClientePorId() {
        Cliente cliente = TestFixtures.cliente(1L, TestFixtures.usuario(10L));
        BuscarClientePorIdUseCase useCase = new BuscarClientePorIdUseCase(clienteRepository);

        when(clienteRepository.buscarPorId(1L)).thenReturn(Optional.of(cliente));

        Cliente resultado = useCase.executar(1L);

        assertSame(cliente, resultado);
        verify(clienteRepository).buscarPorId(1L);
    }

    @Test
    @DisplayName("Deve lancar excecao ao buscar cliente por id inexistente")
    void deveLancarExcecaoAoBuscarClientePorIdInexistente() {
        BuscarClientePorIdUseCase useCase = new BuscarClientePorIdUseCase(clienteRepository);

        when(clienteRepository.buscarPorId(1L)).thenReturn(Optional.empty());

        EntityNotFoundException exception = assertThrows(
                EntityNotFoundException.class,
                () -> useCase.executar(1L)
        );

        assertEquals("Cliente com id [1] não encontrado", exception.getMessage());
    }

    @Test
    @DisplayName("Deve listar clientes")
    void deveListarClientes() {
        List<Cliente> clientes = List.of(
                TestFixtures.cliente(1L, TestFixtures.usuario(10L)),
                TestFixtures.cliente(2L, TestFixtures.usuario(20L))
        );
        ListarClientesUseCase useCase = new ListarClientesUseCase(clienteRepository);

        when(clienteRepository.listarTodos()).thenReturn(clientes);

        List<Cliente> resultado = useCase.executar();

        assertEquals(2, resultado.size());
        assertSame(clientes, resultado);
    }

    @Test
    @DisplayName("Deve deletar cliente existente")
    void deveDeletarClienteExistente() {
        DeletarClienteUseCase useCase = new DeletarClienteUseCase(clienteRepository, buscarClientePorIdUseCase);
        Cliente cliente = TestFixtures.cliente(1L, TestFixtures.usuario(10L));

        when(buscarClientePorIdUseCase.executar(1L)).thenReturn(cliente);

        useCase.executar(1L);

        verify(buscarClientePorIdUseCase).executar(1L);
        verify(clienteRepository).deletar(1L);
    }

    @Test
    @DisplayName("Deve permitir usuario sem cliente vinculado")
    void devePermitirUsuarioSemClienteVinculado() {
        ValidarClientesComMesmoUsuarioUseCase useCase = new ValidarClientesComMesmoUsuarioUseCase(clienteRepository);

        when(clienteRepository.listarTodos()).thenReturn(List.of(TestFixtures.cliente(1L, TestFixtures.usuario(10L))));

        assertDoesNotThrow(() -> useCase.executar(20L));
    }

    @Test
    @DisplayName("Deve lancar excecao quando usuario ja possui cliente vinculado")
    void deveLancarExcecaoQuandoUsuarioJaPossuiClienteVinculado() {
        ValidarClientesComMesmoUsuarioUseCase useCase = new ValidarClientesComMesmoUsuarioUseCase(clienteRepository);

        when(clienteRepository.listarTodos()).thenReturn(List.of(TestFixtures.cliente(1L, TestFixtures.usuario(10L))));

        BusinessException exception = assertThrows(BusinessException.class, () -> useCase.executar(10L));

        assertEquals("Usuário já possui um cliente vinculado", exception.getMessage());
    }
}
