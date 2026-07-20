package br.com.oficina48.application.usecase.cliente;

import br.com.oficina48.domain.model.Cliente;
import br.com.oficina48.domain.model.Usuario;
import br.com.oficina48.domain.repository.ClienteRepository;
import br.com.oficina48.domain.repository.UsuarioRepository;
import br.com.oficina48.infrastructure.exception.EntityNotFoundException;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AtualizarClienteUseCaseTest {

    @Test
    void deveAtualizarClienteSemTrocarUsuario() {
        ClienteRepository repository = mock(ClienteRepository.class);
        UsuarioRepository usuarioRepository = mock(UsuarioRepository.class);
        BuscarClientePorIdUseCase buscar = mock(BuscarClientePorIdUseCase.class);
        ValidarClientesComMesmoUsuarioUseCase validar = mock(ValidarClientesComMesmoUsuarioUseCase.class);
        AtualizarClienteUseCase useCase = new AtualizarClienteUseCase(repository, usuarioRepository, buscar, validar);

        Cliente atual = new Cliente();
        atual.setUsuario(new Usuario(1L));
        Usuario usuarioExistente = new Usuario(1L);
        when(buscar.executar(1L)).thenReturn(atual);
        when(usuarioRepository.buscarPorId(1L)).thenReturn(Optional.of(usuarioExistente));
        when(repository.salvar(atual)).thenReturn(atual);

        Cliente entrada = new Cliente();
        entrada.setNome("Novo");
        entrada.setDocumento("52998224725");
        entrada.setTelefone("11");
        entrada.setUsuario(new Usuario(1L));

        Cliente resultado = useCase.executar(1L, entrada);

        assertSame(atual, resultado);
        assertEquals("Novo", atual.getNome());
        assertSame(usuarioExistente, atual.getUsuario());
        verify(validar, never()).executar(1L);
    }

    @Test
    void deveAtualizarETrocarUsuarioQuandoNecessario() {
        ClienteRepository repository = mock(ClienteRepository.class);
        UsuarioRepository usuarioRepository = mock(UsuarioRepository.class);
        BuscarClientePorIdUseCase buscar = mock(BuscarClientePorIdUseCase.class);
        ValidarClientesComMesmoUsuarioUseCase validar = mock(ValidarClientesComMesmoUsuarioUseCase.class);
        AtualizarClienteUseCase useCase = new AtualizarClienteUseCase(repository, usuarioRepository, buscar, validar);

        Cliente atual = new Cliente();
        atual.setUsuario(new Usuario(1L));
        Usuario novoUsuario = new Usuario(2L);
        when(buscar.executar(1L)).thenReturn(atual);
        when(usuarioRepository.buscarPorId(2L)).thenReturn(Optional.of(novoUsuario));
        when(repository.salvar(atual)).thenReturn(atual);

        Cliente entrada = new Cliente();
        entrada.setNome("Novo");
        entrada.setDocumento("52998224725");
        entrada.setTelefone("11");
        entrada.setUsuario(new Usuario(2L));

        useCase.executar(1L, entrada);

        assertSame(novoUsuario, atual.getUsuario());
        verify(validar).executar(2L);
    }

    @Test
    void deveLancarQuandoUsuarioNaoExiste() {
        ClienteRepository repository = mock(ClienteRepository.class);
        UsuarioRepository usuarioRepository = mock(UsuarioRepository.class);
        BuscarClientePorIdUseCase buscar = mock(BuscarClientePorIdUseCase.class);
        ValidarClientesComMesmoUsuarioUseCase validar = mock(ValidarClientesComMesmoUsuarioUseCase.class);
        AtualizarClienteUseCase useCase = new AtualizarClienteUseCase(repository, usuarioRepository, buscar, validar);

        Cliente atual = new Cliente();
        atual.setUsuario(new Usuario(1L));
        when(buscar.executar(1L)).thenReturn(atual);
        when(usuarioRepository.buscarPorId(2L)).thenReturn(Optional.empty());

        Cliente entrada = new Cliente();
        entrada.setDocumento("52998224725");
        entrada.setUsuario(new Usuario(2L));

        assertThrows(EntityNotFoundException.class, () -> useCase.executar(1L, entrada));
    }
}
