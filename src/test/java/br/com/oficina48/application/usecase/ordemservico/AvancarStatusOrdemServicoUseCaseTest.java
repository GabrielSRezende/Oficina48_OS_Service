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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AvancarStatusOrdemServicoUseCaseTest {

    @Mock
    private OrdemServicoRepository repository;

    @Mock
    private BuscarOrdemServicoPorIdUseCase buscarOrdemServicoPorIdUseCase;

    @InjectMocks
    private AvancarStatusOrdemServicoUseCase avancarStatusOrdemServicoUseCase;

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
    }

    @Test
    @DisplayName("Deve avançar status de RECEBIDA para EM_DIAGNOSTICO")
    void deveAvancarStatusRecebidaParaDiagnostico() {
        when(buscarOrdemServicoPorIdUseCase.executar(1L)).thenReturn(ordemServico);
        when(repository.salvar(any(OrdemServico.class))).thenReturn(ordemServico);

        avancarStatusOrdemServicoUseCase.executar(1L);

        assertEquals(StatusOrdemServico.EM_DIAGNOSTICO, ordemServico.getStatus());

        verify(buscarOrdemServicoPorIdUseCase).executar(1L);
        verify(repository).salvar(ordemServico);
    }

    @Test
    @DisplayName("Deve avançar status de EM_DIAGNOSTICO para AGUARDANDO_APROVACAO")
    void deveAvancarStatusDiagnosticoParaAprovacao() {
        ordemServico.setStatus(StatusOrdemServico.EM_DIAGNOSTICO);

        when(buscarOrdemServicoPorIdUseCase.executar(1L)).thenReturn(ordemServico);
        when(repository.salvar(any(OrdemServico.class))).thenReturn(ordemServico);

        avancarStatusOrdemServicoUseCase.executar(1L);

        assertEquals(StatusOrdemServico.AGUARDANDO_APROVACAO, ordemServico.getStatus());

        verify(buscarOrdemServicoPorIdUseCase).executar(1L);
        verify(repository).salvar(ordemServico);
    }

    @Test
    @DisplayName("Deve avançar status de AGUARDANDO_APROVACAO para EM_EXECUCAO")
    void deveAvancarStatusAprovacaoParaExecucao() {
        ordemServico.setStatus(StatusOrdemServico.AGUARDANDO_APROVACAO);

        when(buscarOrdemServicoPorIdUseCase.executar(1L)).thenReturn(ordemServico);
        when(repository.salvar(any(OrdemServico.class))).thenReturn(ordemServico);

        avancarStatusOrdemServicoUseCase.executar(1L);

        assertEquals(StatusOrdemServico.EM_EXECUCAO, ordemServico.getStatus());

        verify(buscarOrdemServicoPorIdUseCase).executar(1L);
        verify(repository).salvar(ordemServico);
    }

    @Test
    @DisplayName("Deve avançar status de EM_EXECUCAO para FINALIZADA")
    void deveAvancarStatusExecucaoParaFinalizada() {
        ordemServico.setStatus(StatusOrdemServico.EM_EXECUCAO);

        when(buscarOrdemServicoPorIdUseCase.executar(1L)).thenReturn(ordemServico);
        when(repository.salvar(any(OrdemServico.class))).thenReturn(ordemServico);

        avancarStatusOrdemServicoUseCase.executar(1L);

        assertEquals(StatusOrdemServico.FINALIZADA, ordemServico.getStatus());
        assertNotNull(ordemServico.getDataFechamento());

        verify(buscarOrdemServicoPorIdUseCase).executar(1L);
        verify(repository).salvar(ordemServico);
    }

    @Test
    @DisplayName("Deve avançar status de FINALIZADA para ENTREGUE")
    void deveAvancarStatusFinalizadaParaEntregue() {
        ordemServico.setStatus(StatusOrdemServico.FINALIZADA);

        when(buscarOrdemServicoPorIdUseCase.executar(1L)).thenReturn(ordemServico);
        when(repository.salvar(any(OrdemServico.class))).thenReturn(ordemServico);

        avancarStatusOrdemServicoUseCase.executar(1L);

        assertEquals(StatusOrdemServico.ENTREGUE, ordemServico.getStatus());

        verify(buscarOrdemServicoPorIdUseCase).executar(1L);
        verify(repository).salvar(ordemServico);
    }

    @Test
    @DisplayName("Deve lançar exceção quando ordem de serviço não existe")
    void deveLancarExcecaoOrdemServicoNaoExiste() {
        when(buscarOrdemServicoPorIdUseCase.executar(1L)).thenThrow(new EntityNotFoundException("Ordem de Serviço com id [1] não encontrada"));

        EntityNotFoundException excecao = assertThrows(EntityNotFoundException.class, () -> {
            avancarStatusOrdemServicoUseCase.executar(1L);
        });

        assertEquals("Ordem de Serviço com id [1] não encontrada", excecao.getMessage());
        verify(buscarOrdemServicoPorIdUseCase).executar(1L);
        verifyNoInteractions(repository);
    }

    @Test
    @DisplayName("Deve lançar exceção quando status já está ENTREGUE")
    void deveLancarExcecaoStatusJaEntregue() {
        ordemServico.setStatus(StatusOrdemServico.ENTREGUE);

        when(buscarOrdemServicoPorIdUseCase.executar(1L)).thenReturn(ordemServico);

        IllegalStateException excecao = assertThrows(IllegalStateException.class, () -> {
            avancarStatusOrdemServicoUseCase.executar(1L);
        });

        assertEquals("Não é possível avançar", excecao.getMessage());
        verify(buscarOrdemServicoPorIdUseCase).executar(1L);
        verifyNoInteractions(repository);
    }
}
