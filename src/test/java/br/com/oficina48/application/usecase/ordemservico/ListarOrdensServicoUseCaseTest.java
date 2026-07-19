package br.com.oficina48.application.usecase.ordemservico;

import br.com.oficina48.domain.model.OrdemServico;
import br.com.oficina48.domain.repository.OrdemServicoRepository;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ListarOrdensServicoUseCaseTest {

    @Test
    void deveListarOrdens() {
        OrdemServicoRepository repository = mock(OrdemServicoRepository.class);
        ListarOrdensServicoUseCase useCase = new ListarOrdensServicoUseCase(repository);
        List<OrdemServico> ordens = List.of(new OrdemServico());
        when(repository.listarTodas()).thenReturn(ordens);

        assertEquals(ordens, useCase.executar());
    }
}
