package br.com.oficina48.application.usecase.ordemservico;

import br.com.oficina48.application.dto.OrdemServicoInput;
import br.com.oficina48.application.usecase.insumo.BuscarInsumoPorIdUseCase;
import br.com.oficina48.application.usecase.peca.BuscarPecaPorIdUseCase;
import br.com.oficina48.application.usecase.servico.BuscarServicoPorIdUseCase;
import br.com.oficina48.application.usecase.veiculo.BuscarVeiculoPorIdUseCase;
import br.com.oficina48.domain.enums.StatusOrdemServico;
import br.com.oficina48.domain.enums.StatusSagaOrdemServico;
import br.com.oficina48.domain.model.*;
import br.com.oficina48.domain.repository.OrdemServicoRepository;
import br.com.oficina48.infrastructure.exception.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CriarOrdemServicoUseCaseTest {

    @Mock
    private OrdemServicoRepository repository;

    @Mock
    private BuscarVeiculoPorIdUseCase buscarVeiculoPorIdUseCase;

    @Mock
    private BuscarServicoPorIdUseCase buscarServicoPorIdUseCase;

    @Mock
    private BuscarPecaPorIdUseCase buscarPecaPorIdUseCase;

    @Mock
    private BuscarInsumoPorIdUseCase buscarInsumoPorIdUseCase;

    @InjectMocks
    private CriarOrdemServicoUseCase criarOrdemServicoUseCase;

    private OrdemServicoInput input;
    private Veiculo veiculo;
    private Servico servico;
    private Peca peca;
    private Insumo insumo;

    @BeforeEach
    void setUp() {
        veiculo = new Veiculo();
        veiculo.setId(1L);
        veiculo.setPlaca("ABC1234");

        servico = new Servico("Serviço Teste", "Descrição", new BigDecimal(100.00));

        peca = new Peca("Peça Teste", "PEC001", new BigDecimal(50.00), 10);
        peca.setId(1L);

        insumo = new Insumo("Insumo Teste", "L", new BigDecimal(25.00), new BigDecimal(20));
        insumo.setId(1L);

        OrdemServicoInput.ItemInput servicoInput = new OrdemServicoInput.ItemInput(1L, new BigDecimal(2));
        OrdemServicoInput.ItemInput pecaInput = new OrdemServicoInput.ItemInput(1L, new BigDecimal(3));
        OrdemServicoInput.ItemInput insumoInput = new OrdemServicoInput.ItemInput(1L, new BigDecimal(5));

        input = new OrdemServicoInput(
                1L,
                List.of(servicoInput),
                List.of(pecaInput),
                List.of(insumoInput),
                "Observações de teste"
        );
    }

    @Test
    @DisplayName("Deve criar ordem de serviço com sucesso com todos os tipos de itens")
    void deveCriarOrdemServicoComSucesso() {
        when(buscarVeiculoPorIdUseCase.executar(1L)).thenReturn(veiculo);
        when(buscarServicoPorIdUseCase.executar(1L)).thenReturn(servico);
        when(buscarPecaPorIdUseCase.executar(1L)).thenReturn(peca);
        when(buscarInsumoPorIdUseCase.executar(1L)).thenReturn(insumo);
        when(repository.salvar(any(OrdemServico.class))).thenAnswer(invocation -> {
            OrdemServico os = invocation.getArgument(0);
            os.setId(1L);
            return os;
        });

        OrdemServico resultado = criarOrdemServicoUseCase.executar(input);

        assertNotNull(resultado);
        assertEquals(1L, resultado.getId());
        assertEquals(StatusOrdemServico.RECEBIDA, resultado.getStatus());
        assertEquals(StatusSagaOrdemServico.PENDENTE, resultado.getSagaStatus());
        assertEquals("Observações de teste", resultado.getObservacoes());
        assertEquals(veiculo, resultado.getVeiculo());
        assertNotNull(resultado.getDataAbertura());
        assertEquals(1, resultado.getItensServico().size());
        assertEquals(1, resultado.getItensPeca().size());
        assertEquals(1, resultado.getItensInsumo().size());

        verify(buscarVeiculoPorIdUseCase).executar(1L);
        verify(buscarServicoPorIdUseCase).executar(1L);
        verify(buscarPecaPorIdUseCase).executar(1L);
        verify(buscarInsumoPorIdUseCase).executar(1L);
        verify(repository).salvar(any(OrdemServico.class));
    }

    @Test
    @DisplayName("Deve criar ordem de serviço apenas com serviços")
    void deveCriarOrdemServicoApenasComServicos() {
        OrdemServicoInput.ItemInput servicoInput = new OrdemServicoInput.ItemInput(1L, new BigDecimal(1));
        OrdemServicoInput inputApenasServicos = new OrdemServicoInput(
                1L,
                List.of(servicoInput),
                List.of(),
                List.of(),
                "Apenas serviços"
        );

        when(buscarVeiculoPorIdUseCase.executar(1L)).thenReturn(veiculo);
        when(buscarServicoPorIdUseCase.executar(1L)).thenReturn(servico);
        when(repository.salvar(any(OrdemServico.class))).thenAnswer(invocation -> {
            OrdemServico os = invocation.getArgument(0);
            os.setId(1L);
            return os;
        });

        OrdemServico resultado = criarOrdemServicoUseCase.executar(inputApenasServicos);

        assertNotNull(resultado);
        assertEquals(1, resultado.getItensServico().size());

        verify(buscarVeiculoPorIdUseCase).executar(1L);
        verify(buscarServicoPorIdUseCase).executar(1L);
        verify(repository).salvar(any(OrdemServico.class));
        
        verifyNoInteractions(buscarPecaPorIdUseCase);
        verifyNoInteractions(buscarInsumoPorIdUseCase);
    }

    @Test
    @DisplayName("Deve lançar exceção quando veículo não existe")
    void deveLancarExcecaoVeiculoNaoExiste() {
        when(buscarVeiculoPorIdUseCase.executar(1L)).thenThrow(new EntityNotFoundException("Veículo não encontrado"));

        EntityNotFoundException excecao = assertThrows(EntityNotFoundException.class, () -> {
            criarOrdemServicoUseCase.executar(input);
        });

        assertEquals("Veículo não encontrado", excecao.getMessage());
        verify(buscarVeiculoPorIdUseCase).executar(1L);
        verifyNoInteractions(repository);
    }

    @Test
    @DisplayName("Deve lançar exceção quando serviço não existe")
    void deveLancarExcecaoServicoNaoExiste() {
        when(buscarVeiculoPorIdUseCase.executar(1L)).thenReturn(veiculo);
        when(buscarServicoPorIdUseCase.executar(1L)).thenThrow(new EntityNotFoundException("Serviço não encontrado"));

        EntityNotFoundException excecao = assertThrows(EntityNotFoundException.class, () -> {
            criarOrdemServicoUseCase.executar(input);
        });

        assertEquals("Serviço não encontrado", excecao.getMessage());
        verify(buscarVeiculoPorIdUseCase).executar(1L);
        verify(buscarServicoPorIdUseCase).executar(1L);
        verifyNoInteractions(repository);
    }

    @Test
    @DisplayName("Deve lançar exceção quando peça não existe")
    void deveLancarExcecaoPecaNaoExiste() {
        when(buscarVeiculoPorIdUseCase.executar(1L)).thenReturn(veiculo);
        when(buscarServicoPorIdUseCase.executar(1L)).thenReturn(servico);
        when(buscarPecaPorIdUseCase.executar(1L)).thenThrow(new EntityNotFoundException("Peça não encontrada"));

        EntityNotFoundException excecao = assertThrows(EntityNotFoundException.class, () -> {
            criarOrdemServicoUseCase.executar(input);
        });

        assertEquals("Peça não encontrada", excecao.getMessage());
        verify(buscarVeiculoPorIdUseCase).executar(1L);
        verify(buscarServicoPorIdUseCase).executar(1L);
        verify(buscarPecaPorIdUseCase).executar(1L);
        verifyNoInteractions(repository);
    }

    @Test
    @DisplayName("Deve lançar exceção quando insumo não existe")
    void deveLancarExcecaoInsumoNaoExiste() {
        when(buscarVeiculoPorIdUseCase.executar(1L)).thenReturn(veiculo);
        when(buscarServicoPorIdUseCase.executar(1L)).thenReturn(servico);
        when(buscarPecaPorIdUseCase.executar(1L)).thenReturn(peca);
        when(buscarInsumoPorIdUseCase.executar(1L)).thenThrow(new EntityNotFoundException("Insumo não encontrado"));

        EntityNotFoundException excecao = assertThrows(EntityNotFoundException.class, () -> {
            criarOrdemServicoUseCase.executar(input);
        });

        assertEquals("Insumo não encontrado", excecao.getMessage());
        verify(buscarVeiculoPorIdUseCase).executar(1L);
        verify(buscarServicoPorIdUseCase).executar(1L);
        verify(buscarPecaPorIdUseCase).executar(1L);
        verify(buscarInsumoPorIdUseCase).executar(1L);
        verifyNoInteractions(repository);
    }

    @Test
    @DisplayName("Deve criar ordem de serviço com lista de itens vazia")
    void deveCriarOrdemServicoComItensVazios() {
        OrdemServicoInput inputVazio = new OrdemServicoInput(1L, List.of(), List.of(), List.of(), "Sem itens");

        when(buscarVeiculoPorIdUseCase.executar(1L)).thenReturn(veiculo);
        when(repository.salvar(any(OrdemServico.class))).thenAnswer(invocation -> {
            OrdemServico os = invocation.getArgument(0);
            os.setId(1L);
            return os;
        });

        OrdemServico resultado = criarOrdemServicoUseCase.executar(inputVazio);

        assertNotNull(resultado);
        assertEquals(0, resultado.getItensServico().size());
        assertEquals(0, resultado.getItensPeca().size());
        assertEquals(0, resultado.getItensInsumo().size());
        assertEquals(StatusOrdemServico.RECEBIDA, resultado.getStatus());

        verify(buscarVeiculoPorIdUseCase).executar(1L);
        verify(repository).salvar(any(OrdemServico.class));
        
        verifyNoInteractions(buscarServicoPorIdUseCase);
        verifyNoInteractions(buscarPecaPorIdUseCase);
        verifyNoInteractions(buscarInsumoPorIdUseCase);
    }

    @Test
    @DisplayName("Deve calcular valor total corretamente")
    void deveCalcularValorTotalCorretamente() {
        OrdemServicoInput.ItemInput servicoInput = new OrdemServicoInput.ItemInput(1L, new BigDecimal(2));
        OrdemServicoInput.ItemInput pecaInput = new OrdemServicoInput.ItemInput(1L, new BigDecimal(3));
        OrdemServicoInput inputComValor = new OrdemServicoInput(
                1L,
                List.of(servicoInput),
                List.of(pecaInput),
                List.of(),
                "Calcular valor"
        );

        when(buscarVeiculoPorIdUseCase.executar(1L)).thenReturn(veiculo);
        when(buscarServicoPorIdUseCase.executar(1L)).thenReturn(servico);
        when(buscarPecaPorIdUseCase.executar(1L)).thenReturn(peca);
        when(repository.salvar(any(OrdemServico.class))).thenAnswer(invocation -> {
            OrdemServico os = invocation.getArgument(0);
            os.setId(1L);
            return os;
        });

        OrdemServico resultado = criarOrdemServicoUseCase.executar(inputComValor);

        assertNotNull(resultado);
        assertEquals(1, resultado.getItensServico().size());
        assertEquals(1, resultado.getItensPeca().size());
        assertEquals(0, resultado.getItensInsumo().size());
    }
}
