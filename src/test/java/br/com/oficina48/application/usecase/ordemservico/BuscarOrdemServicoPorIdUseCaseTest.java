package br.com.oficina48.application.usecase.ordemservico;

import br.com.oficina48.domain.enums.StatusOrdemServico;
import br.com.oficina48.domain.model.OrdemServico;
import br.com.oficina48.domain.model.Veiculo;
import br.com.oficina48.domain.repository.OrdemServicoRepository;
import br.com.oficina48.infrastructure.exception.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BuscarOrdemServicoPorIdUseCaseTest {

    @Mock
    private OrdemServicoRepository repository;

    @InjectMocks
    private BuscarOrdemServicoPorIdUseCase buscarOrdemServicoPorIdUseCase;

    private OrdemServico ordemServico;

    @BeforeEach
    void setUp() {
        Veiculo veiculo = new Veiculo();
        veiculo.setId(1L);
        veiculo.setPlaca("ABC1234");

        ordemServico = new OrdemServico();
        ordemServico.setId(1L);
        ordemServico.setStatus(StatusOrdemServico.RECEBIDA);
        ordemServico.setDataAbertura(LocalDateTime.now());
        ordemServico.setVeiculo(veiculo);
        ordemServico.setObservacoes("Observações de teste");
    }

    @Test
    @DisplayName("Deve buscar ordem de serviço por ID com sucesso")
    void deveBuscarOrdemServicoPorIdComSucesso() {
        when(repository.buscarPorId(1L)).thenReturn(Optional.of(ordemServico));

        OrdemServico resultado = buscarOrdemServicoPorIdUseCase.executar(1L);

        assertNotNull(resultado);
        assertEquals(1L, resultado.getId());
        assertEquals(StatusOrdemServico.RECEBIDA, resultado.getStatus());
        assertEquals("ABC1234", resultado.getVeiculo().getPlaca());
        assertEquals("Observações de teste", resultado.getObservacoes());

        verify(repository).buscarPorId(1L);
    }

    @Test
    @DisplayName("Deve lançar exceção quando ordem de serviço não existe")
    void deveLancarExcecaoOrdemServicoNaoExiste() {
        when(repository.buscarPorId(999L)).thenReturn(Optional.empty());

        EntityNotFoundException excecao = assertThrows(EntityNotFoundException.class, () -> {
            buscarOrdemServicoPorIdUseCase.executar(999L);
        });

        assertEquals("Ordem de Serviço com id [999] não encontrada", excecao.getMessage());
        verify(repository).buscarPorId(999L);
    }

    @Test
    @DisplayName("Deve buscar ordem de serviço com status EM_EXECUCAO")
    void deveBuscarOrdemServicoComStatusEmExecucao() {
        ordemServico.setStatus(StatusOrdemServico.EM_EXECUCAO);
        ordemServico.setDataAbertura(LocalDateTime.now().minusHours(2));

        when(repository.buscarPorId(1L)).thenReturn(Optional.of(ordemServico));

        OrdemServico resultado = buscarOrdemServicoPorIdUseCase.executar(1L);

        assertNotNull(resultado);
        assertEquals(StatusOrdemServico.EM_EXECUCAO, resultado.getStatus());
        assertNotNull(resultado.getDataAbertura());

        verify(repository).buscarPorId(1L);
    }

    @Test
    @DisplayName("Deve buscar ordem de serviço finalizada")
    void deveBuscarOrdemServicoFinalizada() {
        ordemServico.setStatus(StatusOrdemServico.FINALIZADA);

        when(repository.buscarPorId(1L)).thenReturn(Optional.of(ordemServico));

        OrdemServico resultado = buscarOrdemServicoPorIdUseCase.executar(1L);

        assertNotNull(resultado);
        assertEquals(StatusOrdemServico.FINALIZADA, resultado.getStatus());

        verify(repository).buscarPorId(1L);
    }

    @Test
    @DisplayName("Deve buscar ordem de serviço entregue")
    void deveBuscarOrdemServicoEntregue() {
        ordemServico.setStatus(StatusOrdemServico.ENTREGUE);

        when(repository.buscarPorId(1L)).thenReturn(Optional.of(ordemServico));

        OrdemServico resultado = buscarOrdemServicoPorIdUseCase.executar(1L);

        assertNotNull(resultado);
        assertEquals(StatusOrdemServico.ENTREGUE, resultado.getStatus());

        verify(repository).buscarPorId(1L);
    }

    @Test
    @DisplayName("Deve buscar ordem de serviço sem observações")
    void deveBuscarOrdemServicoSemObservacoes() {
        ordemServico.setObservacoes(null);

        when(repository.buscarPorId(1L)).thenReturn(Optional.of(ordemServico));

        OrdemServico resultado = buscarOrdemServicoPorIdUseCase.executar(1L);

        assertNotNull(resultado);
        assertNull(resultado.getObservacoes());

        verify(repository).buscarPorId(1L);
    }

    @Test
    @DisplayName("Deve buscar ordem de serviço com observações vazias")
    void deveBuscarOrdemServicoComObservacoesVazias() {
        ordemServico.setObservacoes("");

        when(repository.buscarPorId(1L)).thenReturn(Optional.of(ordemServico));

        OrdemServico resultado = buscarOrdemServicoPorIdUseCase.executar(1L);

        assertNotNull(resultado);
        assertEquals("", resultado.getObservacoes());

        verify(repository).buscarPorId(1L);
    }
}
