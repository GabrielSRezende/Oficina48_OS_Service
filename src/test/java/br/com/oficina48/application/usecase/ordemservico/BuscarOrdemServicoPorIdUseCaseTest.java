package br.com.oficina48.application.usecase.ordemservico;

import br.com.oficina48.domain.model.OrdemServico;
import br.com.oficina48.domain.repository.OrdemServicoRepository;
import br.com.oficina48.infrastructure.exception.EntityNotFoundException;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class BuscarOrdemServicoPorIdUseCaseTest {

    @Test
    void deveBuscarPorId() {
        OrdemServicoRepository repository = mock(OrdemServicoRepository.class);
        BuscarOrdemServicoPorIdUseCase useCase = new BuscarOrdemServicoPorIdUseCase(repository);
        OrdemServico ordemServico = new OrdemServico();
        when(repository.buscarPorId(1L)).thenReturn(Optional.of(ordemServico));

        assertSame(ordemServico, useCase.executar(1L));
    }

    @Test
    void deveLancarQuandoNaoEncontrado() {
        OrdemServicoRepository repository = mock(OrdemServicoRepository.class);
        BuscarOrdemServicoPorIdUseCase useCase = new BuscarOrdemServicoPorIdUseCase(repository);
        when(repository.buscarPorId(1L)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> useCase.executar(1L));
    }
}
