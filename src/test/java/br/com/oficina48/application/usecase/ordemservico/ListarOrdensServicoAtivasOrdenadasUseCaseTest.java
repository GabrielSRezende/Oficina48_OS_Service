package br.com.oficina48.application.usecase.ordemservico;

import br.com.oficina48.domain.model.OrdemServico;
import br.com.oficina48.domain.repository.OrdemServicoRepository;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ListarOrdensServicoAtivasOrdenadasUseCaseTest {

    @Test
    void deveListarAtivasOrdenadas() {
        OrdemServicoRepository repository = mock(OrdemServicoRepository.class);
        ListarOrdensServicoAtivasOrdenadasUseCase useCase = new ListarOrdensServicoAtivasOrdenadasUseCase(repository);
        List<OrdemServico> ordens = List.of(new OrdemServico());
        when(repository.listarAtivasOrdenadas()).thenReturn(ordens);

        assertEquals(ordens, useCase.executar());
    }
}
