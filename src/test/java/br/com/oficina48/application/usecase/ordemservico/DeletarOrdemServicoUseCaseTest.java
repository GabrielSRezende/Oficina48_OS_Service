package br.com.oficina48.application.usecase.ordemservico;

import br.com.oficina48.domain.model.OrdemServico;
import br.com.oficina48.domain.repository.OrdemServicoRepository;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class DeletarOrdemServicoUseCaseTest {

    @Test
    void deveBuscarEDeletar() {
        BuscarOrdemServicoPorIdUseCase buscar = mock(BuscarOrdemServicoPorIdUseCase.class);
        OrdemServicoRepository repository = mock(OrdemServicoRepository.class);
        DeletarOrdemServicoUseCase useCase = new DeletarOrdemServicoUseCase(buscar, repository);
        when(buscar.executar(1L)).thenReturn(new OrdemServico());

        useCase.executar(1L);

        verify(buscar).executar(1L);
        verify(repository).deletar(1L);
    }
}
