package br.com.oficina48.application.usecase.ordemservico;

import br.com.oficina48.domain.enums.StatusOrdemServico;
import br.com.oficina48.domain.model.OrdemServico;
import br.com.oficina48.domain.repository.OrdemServicoRepository;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AguardarAprovacaoOrdemServicoUseCaseTest {

    @Test
    void deveAlterarStatusParaAguardandoAprovacao() {
        BuscarOrdemServicoPorIdUseCase buscar = mock(BuscarOrdemServicoPorIdUseCase.class);
        OrdemServicoRepository repository = mock(OrdemServicoRepository.class);
        AguardarAprovacaoOrdemServicoUseCase useCase = new AguardarAprovacaoOrdemServicoUseCase(repository, buscar);
        OrdemServico ordem = new OrdemServico();
        ordem.setId(1L);
        ordem.setStatus(StatusOrdemServico.EM_DIAGNOSTICO);
        ordem.setDataAbertura(LocalDateTime.now().minusHours(1));
        when(buscar.executar(1L)).thenReturn(ordem);

        useCase.executar(1L);

        assertEquals(StatusOrdemServico.AGUARDANDO_APROVACAO, ordem.getStatus());
        verify(repository).salvar(ordem);
    }
}
