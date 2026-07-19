package br.com.oficina48.application.usecase.ordemservico;

import br.com.oficina48.application.usecase.usuario.BuscarUsuarioPorEmailUseCase;
import br.com.oficina48.domain.model.OrdemServico;
import br.com.oficina48.domain.model.Usuario;
import br.com.oficina48.domain.repository.OrdemServicoRepository;
import br.com.oficina48.infrastructure.exception.EntityNotFoundException;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class BuscarOrdemServicoClienteUseCaseTest {

    @Test
    void deveBuscarOsDoCliente() {
        BuscarUsuarioPorEmailUseCase buscarUsuario = mock(BuscarUsuarioPorEmailUseCase.class);
        OrdemServicoRepository repository = mock(OrdemServicoRepository.class);
        BuscarOrdemServicoClienteUseCase useCase = new BuscarOrdemServicoClienteUseCase(buscarUsuario, repository);
        OrdemServico ordem = new OrdemServico();
        when(buscarUsuario.executar("a@b.com")).thenReturn(new Usuario(1L));
        when(repository.buscarPorIdEUsuario(2L, 1L)).thenReturn(Optional.of(ordem));

        assertSame(ordem, useCase.executar(2L, "a@b.com"));
    }

    @Test
    void deveLancarQuandoNaoEncontrarOuNegarAcesso() {
        BuscarUsuarioPorEmailUseCase buscarUsuario = mock(BuscarUsuarioPorEmailUseCase.class);
        OrdemServicoRepository repository = mock(OrdemServicoRepository.class);
        BuscarOrdemServicoClienteUseCase useCase = new BuscarOrdemServicoClienteUseCase(buscarUsuario, repository);
        when(buscarUsuario.executar("a@b.com")).thenReturn(new Usuario(1L));
        when(repository.buscarPorIdEUsuario(2L, 1L)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> useCase.executar(2L, "a@b.com"));
    }
}
