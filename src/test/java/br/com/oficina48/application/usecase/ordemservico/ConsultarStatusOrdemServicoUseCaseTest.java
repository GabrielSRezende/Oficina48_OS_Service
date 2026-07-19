package br.com.oficina48.application.usecase.ordemservico;

import br.com.oficina48.domain.enums.StatusOrdemServico;
import br.com.oficina48.domain.model.OrdemServico;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ConsultarStatusOrdemServicoUseCaseTest {

    @Test
    void deveConsultarStatus() {
        BuscarOrdemServicoPorIdUseCase buscar = mock(BuscarOrdemServicoPorIdUseCase.class);
        ConsultarStatusOrdemServicoUseCase useCase = new ConsultarStatusOrdemServicoUseCase(buscar);
        OrdemServico ordemServico = new OrdemServico();
        ordemServico.setStatus(StatusOrdemServico.EM_EXECUCAO);
        when(buscar.executar(1L)).thenReturn(ordemServico);

        assertEquals(StatusOrdemServico.EM_EXECUCAO, useCase.executar(1L));
    }
}
