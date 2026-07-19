package br.com.oficina48.application.usecase.ordemservico;

import br.com.oficina48.application.dto.EditarOrdemServicoInput;
import br.com.oficina48.application.usecase.veiculo.BuscarVeiculoPorIdUseCase;
import br.com.oficina48.domain.enums.StatusOrdemServico;
import br.com.oficina48.domain.model.OrdemServico;
import br.com.oficina48.domain.model.Veiculo;
import br.com.oficina48.domain.repository.OrdemServicoRepository;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class EditarOrdemServicoUseCaseTest {

    @Test
    void deveEditarComNovoVeiculo() {
        BuscarOrdemServicoPorIdUseCase buscarOrdem = mock(BuscarOrdemServicoPorIdUseCase.class);
        BuscarVeiculoPorIdUseCase buscarVeiculo = mock(BuscarVeiculoPorIdUseCase.class);
        OrdemServicoRepository repository = mock(OrdemServicoRepository.class);
        EditarOrdemServicoUseCase useCase = new EditarOrdemServicoUseCase(buscarOrdem, buscarVeiculo, repository);
        OrdemServico ordem = new OrdemServico();
        ordem.setStatus(StatusOrdemServico.RECEBIDA);
        Veiculo atual = new Veiculo();
        ordem.setVeiculo(atual);
        Veiculo novo = new Veiculo();
        when(buscarOrdem.executar(1L)).thenReturn(ordem);
        when(buscarVeiculo.executar(2L)).thenReturn(novo);
        when(repository.salvar(ordem)).thenReturn(ordem);

        OrdemServico resultado = useCase.executar(1L, new EditarOrdemServicoInput(2L, "nova"));

        assertSame(novo, resultado.getVeiculo());
        assertEquals("nova", resultado.getObservacoes());
    }

    @Test
    void deveEditarMantendoVeiculoAtual() {
        BuscarOrdemServicoPorIdUseCase buscarOrdem = mock(BuscarOrdemServicoPorIdUseCase.class);
        BuscarVeiculoPorIdUseCase buscarVeiculo = mock(BuscarVeiculoPorIdUseCase.class);
        OrdemServicoRepository repository = mock(OrdemServicoRepository.class);
        EditarOrdemServicoUseCase useCase = new EditarOrdemServicoUseCase(buscarOrdem, buscarVeiculo, repository);
        OrdemServico ordem = new OrdemServico();
        ordem.setStatus(StatusOrdemServico.EM_DIAGNOSTICO);
        Veiculo atual = new Veiculo();
        ordem.setVeiculo(atual);
        when(buscarOrdem.executar(1L)).thenReturn(ordem);
        when(repository.salvar(ordem)).thenReturn(ordem);

        OrdemServico resultado = useCase.executar(1L, new EditarOrdemServicoInput(null, "ajustada"));

        assertSame(atual, resultado.getVeiculo());
        assertEquals("ajustada", resultado.getObservacoes());
    }
}
