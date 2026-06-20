package br.com.oficina48.application.usecase.ordemservico;

import br.com.oficina48.TestFixtures;
import br.com.oficina48.application.dto.AdicionarItensInput;
import br.com.oficina48.application.dto.EditarOrdemServicoInput;
import br.com.oficina48.application.dto.ItemQuantidadeInput;
import br.com.oficina48.domain.enums.StatusOrdemServico;
import br.com.oficina48.domain.enums.TipoItemOrdemServico;
import br.com.oficina48.domain.model.Insumo;
import br.com.oficina48.domain.model.ItemInsumo;
import br.com.oficina48.domain.model.ItemPeca;
import br.com.oficina48.domain.model.ItemServico;
import br.com.oficina48.domain.model.OrdemServico;
import br.com.oficina48.domain.model.Peca;
import br.com.oficina48.domain.model.Servico;
import br.com.oficina48.domain.model.Veiculo;
import br.com.oficina48.domain.repository.OrdemServicoRepository;
import br.com.oficina48.application.usecase.insumo.BuscarInsumoPorIdUseCase;
import br.com.oficina48.application.usecase.peca.BuscarPecaPorIdUseCase;
import br.com.oficina48.application.usecase.servico.BuscarServicoPorIdUseCase;
import br.com.oficina48.application.usecase.veiculo.BuscarVeiculoPorIdUseCase;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrdemServicoItemUseCasesTest {

    @Mock
    private OrdemServicoRepository repository;

    @Mock
    private BuscarOrdemServicoPorIdUseCase buscarOrdemServicoPorIdUseCase;

    @Mock
    private BuscarServicoPorIdUseCase buscarServicoPorIdUseCase;

    @Mock
    private BuscarPecaPorIdUseCase buscarPecaPorIdUseCase;

    @Mock
    private BuscarInsumoPorIdUseCase buscarInsumoPorIdUseCase;

    @Mock
    private BuscarVeiculoPorIdUseCase buscarVeiculoPorIdUseCase;

    @Mock
    private AdicionarServicosOrdemServicoUseCase adicionarServicosOrdemServicoUseCase;

    @Mock
    private AdicionarPecasOrdemServicoUseCase adicionarPecasOrdemServicoUseCase;

    @Mock
    private AdicionarInsumosOrdemServicoUseCase adicionarInsumosOrdemServicoUseCase;

    @Test
    @DisplayName("Deve adicionar servico novo na ordem")
    void deveAdicionarServicoNovoNaOrdem() {
        Servico servico = TestFixtures.servico(1L);
        OrdemServico ordemServico = TestFixtures.ordemServico(
                1L,
                StatusOrdemServico.RECEBIDA,
                TestFixtures.veiculo(1L, TestFixtures.cliente(1L, TestFixtures.usuario(1L)))
        );
        AdicionarServicosOrdemServicoUseCase useCase = new AdicionarServicosOrdemServicoUseCase(buscarServicoPorIdUseCase);

        when(buscarServicoPorIdUseCase.executar(1L)).thenReturn(servico);

        useCase.executar(ordemServico, List.of(new ItemQuantidadeInput(1L, 2.0)));

        assertEquals(1, ordemServico.getItensServico().size());
        assertEquals(2, ordemServico.getItensServico().get(0).getQuantidade());
        assertEquals(0, servico.getPrecoBase().compareTo(ordemServico.getItensServico().get(0).getValorUnitario()));
    }

    @Test
    @DisplayName("Deve somar quantidade quando servico ja existir na ordem")
    void deveSomarQuantidadeQuandoServicoJaExistir() {
        Servico servico = TestFixtures.servico(1L);
        OrdemServico ordemServico = TestFixtures.ordemServico(
                1L,
                StatusOrdemServico.RECEBIDA,
                TestFixtures.veiculo(1L, TestFixtures.cliente(1L, TestFixtures.usuario(1L)))
        );
        ordemServico.setItensServico(List.of(new ItemServico(servico, 1, new BigDecimal("10.00"))));
        AdicionarServicosOrdemServicoUseCase useCase = new AdicionarServicosOrdemServicoUseCase(buscarServicoPorIdUseCase);

        when(buscarServicoPorIdUseCase.executar(1L)).thenReturn(servico);

        useCase.executar(ordemServico, List.of(new ItemQuantidadeInput(1L, 2.0)));

        assertEquals(3, ordemServico.getItensServico().get(0).getQuantidade());
        assertEquals(0, servico.getPrecoBase().compareTo(ordemServico.getItensServico().get(0).getValorUnitario()));
    }

    @Test
    @DisplayName("Deve adicionar peca nova na ordem")
    void deveAdicionarPecaNovaNaOrdem() {
        Peca peca = TestFixtures.peca(1L);
        OrdemServico ordemServico = TestFixtures.ordemServico(
                1L,
                StatusOrdemServico.RECEBIDA,
                TestFixtures.veiculo(1L, TestFixtures.cliente(1L, TestFixtures.usuario(1L)))
        );
        AdicionarPecasOrdemServicoUseCase useCase = new AdicionarPecasOrdemServicoUseCase(buscarPecaPorIdUseCase);

        when(buscarPecaPorIdUseCase.executar(1L)).thenReturn(peca);

        useCase.executar(ordemServico, List.of(new ItemQuantidadeInput(1L, 2.0)));

        assertEquals(1, ordemServico.getItensPeca().size());
        assertEquals(2, ordemServico.getItensPeca().get(0).getQuantidade());
    }

    @Test
    @DisplayName("Deve somar quantidade quando peca ja existir na ordem")
    void deveSomarQuantidadeQuandoPecaJaExistir() {
        Peca peca = TestFixtures.peca(1L);
        OrdemServico ordemServico = TestFixtures.ordemServico(
                1L,
                StatusOrdemServico.RECEBIDA,
                TestFixtures.veiculo(1L, TestFixtures.cliente(1L, TestFixtures.usuario(1L)))
        );
        ordemServico.setItensPeca(List.of(new ItemPeca(peca, 1, new BigDecimal("10.00"))));
        AdicionarPecasOrdemServicoUseCase useCase = new AdicionarPecasOrdemServicoUseCase(buscarPecaPorIdUseCase);

        when(buscarPecaPorIdUseCase.executar(1L)).thenReturn(peca);

        useCase.executar(ordemServico, List.of(new ItemQuantidadeInput(1L, 2.0)));

        assertEquals(3, ordemServico.getItensPeca().get(0).getQuantidade());
        assertEquals(0, peca.getPreco().compareTo(ordemServico.getItensPeca().get(0).getValorUnitario()));
    }

    @Test
    @DisplayName("Deve adicionar insumo novo na ordem")
    void deveAdicionarInsumoNovoNaOrdem() {
        Insumo insumo = TestFixtures.insumo(1L);
        OrdemServico ordemServico = TestFixtures.ordemServico(
                1L,
                StatusOrdemServico.RECEBIDA,
                TestFixtures.veiculo(1L, TestFixtures.cliente(1L, TestFixtures.usuario(1L)))
        );
        AdicionarInsumosOrdemServicoUseCase useCase = new AdicionarInsumosOrdemServicoUseCase(buscarInsumoPorIdUseCase);

        when(buscarInsumoPorIdUseCase.executar(1L)).thenReturn(insumo);

        useCase.executar(ordemServico, List.of(new ItemQuantidadeInput(1L, 2.5)));

        assertEquals(1, ordemServico.getItensInsumo().size());
        assertEquals(0, new BigDecimal("2.5").compareTo(ordemServico.getItensInsumo().get(0).getQuantidade()));
    }

    @Test
    @DisplayName("Deve somar quantidade quando insumo ja existir na ordem")
    void deveSomarQuantidadeQuandoInsumoJaExistir() {
        Insumo insumo = TestFixtures.insumo(1L);
        OrdemServico ordemServico = TestFixtures.ordemServico(
                1L,
                StatusOrdemServico.RECEBIDA,
                TestFixtures.veiculo(1L, TestFixtures.cliente(1L, TestFixtures.usuario(1L)))
        );
        ordemServico.setItensInsumo(List.of(new ItemInsumo(insumo, new BigDecimal("1.0"), new BigDecimal("10.00"))));
        AdicionarInsumosOrdemServicoUseCase useCase = new AdicionarInsumosOrdemServicoUseCase(buscarInsumoPorIdUseCase);

        when(buscarInsumoPorIdUseCase.executar(1L)).thenReturn(insumo);

        useCase.executar(ordemServico, List.of(new ItemQuantidadeInput(1L, 2.5)));

        assertEquals(0, new BigDecimal("3.5").compareTo(ordemServico.getItensInsumo().get(0).getQuantidade()));
        assertEquals(0, insumo.getPrecoUnitario().compareTo(ordemServico.getItensInsumo().get(0).getValorUnitario()));
    }

    @Test
    @DisplayName("Deve despachar adicao de itens por tipo servico")
    void deveDespacharAdicaoDeItensPorTipoServico() {
        OrdemServico ordemServico = TestFixtures.ordemServico(
                1L,
                StatusOrdemServico.RECEBIDA,
                TestFixtures.veiculo(1L, TestFixtures.cliente(1L, TestFixtures.usuario(1L)))
        );
        AdicionarItensOrdemServicoUseCase useCase = new AdicionarItensOrdemServicoUseCase(
                repository,
                buscarOrdemServicoPorIdUseCase,
                adicionarServicosOrdemServicoUseCase,
                adicionarPecasOrdemServicoUseCase,
                adicionarInsumosOrdemServicoUseCase
        );
        AdicionarItensInput input = new AdicionarItensInput(TipoItemOrdemServico.SERVICO, List.of(new ItemQuantidadeInput(1L, 1.0)));

        when(buscarOrdemServicoPorIdUseCase.executar(1L)).thenReturn(ordemServico);

        useCase.executar(1L, input);

        verify(adicionarServicosOrdemServicoUseCase).executar(ordemServico, input.itens());
        verify(adicionarPecasOrdemServicoUseCase, never()).executar(ordemServico, input.itens());
        verify(adicionarInsumosOrdemServicoUseCase, never()).executar(ordemServico, input.itens());
        verify(repository).salvar(ordemServico);
    }

    @Test
    @DisplayName("Deve despachar adicao de itens por tipo peca")
    void deveDespacharAdicaoDeItensPorTipoPeca() {
        OrdemServico ordemServico = TestFixtures.ordemServico(
                1L,
                StatusOrdemServico.RECEBIDA,
                TestFixtures.veiculo(1L, TestFixtures.cliente(1L, TestFixtures.usuario(1L)))
        );
        AdicionarItensOrdemServicoUseCase useCase = new AdicionarItensOrdemServicoUseCase(
                repository,
                buscarOrdemServicoPorIdUseCase,
                adicionarServicosOrdemServicoUseCase,
                adicionarPecasOrdemServicoUseCase,
                adicionarInsumosOrdemServicoUseCase
        );
        AdicionarItensInput input = new AdicionarItensInput(TipoItemOrdemServico.PECA, List.of(new ItemQuantidadeInput(1L, 1.0)));

        when(buscarOrdemServicoPorIdUseCase.executar(1L)).thenReturn(ordemServico);

        useCase.executar(1L, input);

        verify(adicionarPecasOrdemServicoUseCase).executar(ordemServico, input.itens());
        verify(repository).salvar(ordemServico);
    }

    @Test
    @DisplayName("Deve despachar adicao de itens por tipo insumo")
    void deveDespacharAdicaoDeItensPorTipoInsumo() {
        OrdemServico ordemServico = TestFixtures.ordemServico(
                1L,
                StatusOrdemServico.RECEBIDA,
                TestFixtures.veiculo(1L, TestFixtures.cliente(1L, TestFixtures.usuario(1L)))
        );
        AdicionarItensOrdemServicoUseCase useCase = new AdicionarItensOrdemServicoUseCase(
                repository,
                buscarOrdemServicoPorIdUseCase,
                adicionarServicosOrdemServicoUseCase,
                adicionarPecasOrdemServicoUseCase,
                adicionarInsumosOrdemServicoUseCase
        );
        AdicionarItensInput input = new AdicionarItensInput(TipoItemOrdemServico.INSUMO, List.of(new ItemQuantidadeInput(1L, 1.0)));

        when(buscarOrdemServicoPorIdUseCase.executar(1L)).thenReturn(ordemServico);

        useCase.executar(1L, input);

        verify(adicionarInsumosOrdemServicoUseCase).executar(ordemServico, input.itens());
        verify(repository).salvar(ordemServico);
    }

    @Test
    @DisplayName("Deve editar ordem de servico completa")
    void deveEditarOrdemDeServicoCompleta() {
        OrdemServico ordemServico = TestFixtures.ordemServico(
                1L,
                StatusOrdemServico.RECEBIDA,
                TestFixtures.veiculo(1L, TestFixtures.cliente(1L, TestFixtures.usuario(1L)))
        );
        Veiculo novoVeiculo = TestFixtures.veiculo(2L, TestFixtures.cliente(2L, TestFixtures.usuario(2L)));
        Servico servico = TestFixtures.servico(1L);
        Peca peca = TestFixtures.peca(2L);
        Insumo insumo = TestFixtures.insumo(3L);
        EditarOrdemServicoUseCase useCase = new EditarOrdemServicoUseCase(
                buscarOrdemServicoPorIdUseCase,
                buscarVeiculoPorIdUseCase,
                buscarServicoPorIdUseCase,
                buscarPecaPorIdUseCase,
                buscarInsumoPorIdUseCase,
                repository
        );
        EditarOrdemServicoInput input = new EditarOrdemServicoInput(
                2L,
                "Observacao atualizada",
                List.of(new EditarOrdemServicoInput.ItemInput(1L, new BigDecimal("2"))),
                List.of(new EditarOrdemServicoInput.ItemInput(2L, new BigDecimal("1"))),
                List.of(new EditarOrdemServicoInput.ItemInput(3L, new BigDecimal("4.5")))
        );

        when(buscarOrdemServicoPorIdUseCase.executar(1L)).thenReturn(ordemServico);
        when(buscarVeiculoPorIdUseCase.executar(2L)).thenReturn(novoVeiculo);
        when(buscarServicoPorIdUseCase.executar(1L)).thenReturn(servico);
        when(buscarPecaPorIdUseCase.executar(2L)).thenReturn(peca);
        when(buscarInsumoPorIdUseCase.executar(3L)).thenReturn(insumo);
        when(repository.salvar(ordemServico)).thenReturn(ordemServico);

        OrdemServico resultado = useCase.executar(1L, input);

        assertSame(ordemServico, resultado);
        assertSame(novoVeiculo, resultado.getVeiculo());
        assertEquals("Observacao atualizada", resultado.getObservacoes());
        assertEquals(1, resultado.getItensServico().size());
        assertEquals(1, resultado.getItensPeca().size());
        assertEquals(1, resultado.getItensInsumo().size());
    }

    @Test
    @DisplayName("Deve lancar excecao ao editar ordem em status invalido")
    void deveLancarExcecaoAoEditarOrdemEmStatusInvalido() {
        OrdemServico ordemServico = TestFixtures.ordemServico(
                1L,
                StatusOrdemServico.FINALIZADA,
                TestFixtures.veiculo(1L, TestFixtures.cliente(1L, TestFixtures.usuario(1L)))
        );
        EditarOrdemServicoUseCase useCase = new EditarOrdemServicoUseCase(
                buscarOrdemServicoPorIdUseCase,
                buscarVeiculoPorIdUseCase,
                buscarServicoPorIdUseCase,
                buscarPecaPorIdUseCase,
                buscarInsumoPorIdUseCase,
                repository
        );
        EditarOrdemServicoInput input = new EditarOrdemServicoInput(null, "Observacao", null, null, null);

        when(buscarOrdemServicoPorIdUseCase.executar(1L)).thenReturn(ordemServico);

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> useCase.executar(1L, input)
        );

        assertEquals("Ordem de Serviço não pode ser editada no status FINALIZADA", exception.getMessage());
        verify(repository, never()).salvar(ordemServico);
    }
}
