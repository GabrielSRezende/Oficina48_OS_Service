package br.com.oficina48.application.usecase.ordemservico;

import br.com.oficina48.application.dto.OrdemServicoInput;
import br.com.oficina48.application.usecase.veiculo.BuscarVeiculoPorIdUseCase;
import br.com.oficina48.domain.enums.StatusOrdemServico;
import br.com.oficina48.domain.model.OrdemServico;
import br.com.oficina48.domain.model.Veiculo;
import br.com.oficina48.domain.repository.OrdemServicoRepository;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class CriarOrdemServicoUseCaseTest {

    @Test
    void deveCriarOrdemAPartirDeInput() {
        OrdemServicoRepository repository = mock(OrdemServicoRepository.class);
        BuscarVeiculoPorIdUseCase buscarVeiculo = mock(BuscarVeiculoPorIdUseCase.class);
        CriarOrdemServicoUseCase useCase = new CriarOrdemServicoUseCase(repository, buscarVeiculo);
        Veiculo veiculo = new Veiculo();
        veiculo.setId(10L);
        when(buscarVeiculo.executar(10L)).thenReturn(veiculo);
        when(repository.salvar(org.mockito.ArgumentMatchers.any(OrdemServico.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        OrdemServico resultado = useCase.executar(new OrdemServicoInput(10L, "obs"));

        assertSame(veiculo, resultado.getVeiculo());
        assertEquals(StatusOrdemServico.RECEBIDA, resultado.getStatus());
        assertEquals("obs", resultado.getObservacoes());
        assertNotNull(resultado.getSagaId());
        assertNotNull(resultado.getDataAbertura());
    }

    @Test
    void deveCriarOrdemAPartirDeOutra() {
        OrdemServicoRepository repository = mock(OrdemServicoRepository.class);
        BuscarVeiculoPorIdUseCase buscarVeiculo = mock(BuscarVeiculoPorIdUseCase.class);
        CriarOrdemServicoUseCase useCase = new CriarOrdemServicoUseCase(repository, buscarVeiculo);
        OrdemServico base = new OrdemServico();
        Veiculo veiculo = new Veiculo();
        base.setVeiculo(veiculo);
        base.setObservacoes("obs");
        when(repository.salvar(org.mockito.ArgumentMatchers.any(OrdemServico.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        OrdemServico resultado = useCase.executar(base);

        assertSame(veiculo, resultado.getVeiculo());
        assertEquals("obs", resultado.getObservacoes());
        assertEquals(StatusOrdemServico.EM_DIAGNOSTICO, resultado.getStatus());
        assertNotNull(resultado.getSagaId());
        assertNotNull(resultado.getDataAbertura());
        assertNotNull(resultado.getDataUltimaAlteracao());
    }
}
