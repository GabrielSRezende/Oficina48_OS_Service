package br.com.oficina48.application.usecase.ordemservico;

import br.com.oficina48.application.usecase.usuario.BuscarUsuarioPorEmailUseCase;
import br.com.oficina48.domain.model.OrdemServico;
import br.com.oficina48.domain.model.Usuario;
import br.com.oficina48.domain.repository.OrdemServicoRepository;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class BuscarTodasOSClienteOrdemServicoUseCaseTest {

    @Test
    void deveBuscarTodasOsPorCliente() {
        BuscarUsuarioPorEmailUseCase buscarUsuario = mock(BuscarUsuarioPorEmailUseCase.class);
        OrdemServicoRepository repository = mock(OrdemServicoRepository.class);
        BuscarTodasOSClienteOrdemServicoUseCase useCase = new BuscarTodasOSClienteOrdemServicoUseCase(buscarUsuario, repository);
        when(buscarUsuario.executar("a@b.com")).thenReturn(new Usuario(1L));
        List<OrdemServico> ordens = List.of(new OrdemServico());
        when(repository.buscarTodasOSCliente(1L)).thenReturn(ordens);

        assertEquals(ordens, useCase.executar("a@b.com"));
    }
}
