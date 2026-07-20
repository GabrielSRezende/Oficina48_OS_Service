package br.com.oficina48.application.usecase.ordemservico;

import br.com.oficina48.domain.enums.StatusOrdemServico;
import br.com.oficina48.domain.model.OrdemServico;
import br.com.oficina48.domain.repository.OrdemServicoRepository;
import br.com.oficina48.infrastructure.messaging.event.FaturamentoConcluidoEvent;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class EntregarOrdemServicoUseCaseTest {

    @Test
    void deveEntregarPorId() {
        BuscarOrdemServicoPorIdUseCase buscar = mock(BuscarOrdemServicoPorIdUseCase.class);
        OrdemServicoRepository repository = mock(OrdemServicoRepository.class);
        EntregarOrdemServicoUseCase useCase = new EntregarOrdemServicoUseCase(repository, buscar);
        OrdemServico ordem = ordemFinalizada();
        when(buscar.executar(1L)).thenReturn(ordem);

        useCase.executar(1L);

        assertEquals(StatusOrdemServico.ENTREGUE, ordem.getStatus());
        verify(repository).salvar(ordem);
    }

    @Test
    void deveEntregarPorEvento() {
        BuscarOrdemServicoPorIdUseCase buscar = mock(BuscarOrdemServicoPorIdUseCase.class);
        OrdemServicoRepository repository = mock(OrdemServicoRepository.class);
        EntregarOrdemServicoUseCase useCase = new EntregarOrdemServicoUseCase(repository, buscar);
        OrdemServico ordem = ordemFinalizada();
        when(buscar.executar(1L)).thenReturn(ordem);

        useCase.executar(new FaturamentoConcluidoEvent("saga", "evt", LocalDateTime.now(), 1L));

        assertEquals(StatusOrdemServico.ENTREGUE, ordem.getStatus());
        verify(repository).salvar(ordem);
    }

    private OrdemServico ordemFinalizada() {
        OrdemServico ordem = new OrdemServico();
        ordem.setId(1L);
        ordem.setStatus(StatusOrdemServico.FINALIZADA);
        ordem.setDataAbertura(LocalDateTime.now().minusHours(1));
        return ordem;
    }
}
