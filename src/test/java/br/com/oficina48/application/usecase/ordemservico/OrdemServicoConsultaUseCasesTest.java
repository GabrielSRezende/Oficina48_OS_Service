package br.com.oficina48.application.usecase.ordemservico;

import br.com.oficina48.TestFixtures;
import br.com.oficina48.application.dto.ServicoTempoMedioResponse;
import br.com.oficina48.application.dto.TempoMedioServico;
import br.com.oficina48.application.usecase.usuario.BuscarUsuarioPorEmailUseCase;
import br.com.oficina48.domain.enums.StatusOrdemServico;
import br.com.oficina48.domain.model.OrdemServico;
import br.com.oficina48.domain.model.Usuario;
import br.com.oficina48.domain.repository.OrdemServicoRepository;
import br.com.oficina48.infrastructure.exception.EntityNotFoundException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Duration;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrdemServicoConsultaUseCasesTest {

    @Mock
    private OrdemServicoRepository repository;

    @Mock
    private BuscarOrdemServicoPorIdUseCase buscarOrdemServicoPorIdUseCase;

    @Mock
    private BuscarUsuarioPorEmailUseCase buscarUsuarioPorEmailUseCase;

    @Test
    @DisplayName("Deve buscar ordem do cliente pelo usuario")
    void deveBuscarOrdemDoClientePeloUsuario() {
        Usuario usuario = TestFixtures.usuario(10L);
        OrdemServico ordemServico = TestFixtures.ordemServico(
                1L,
                StatusOrdemServico.RECEBIDA,
                TestFixtures.veiculo(1L, TestFixtures.cliente(1L, usuario))
        );
        BuscarOrdemServicoClienteUseCase useCase = new BuscarOrdemServicoClienteUseCase(buscarUsuarioPorEmailUseCase, repository);

        when(buscarUsuarioPorEmailUseCase.executar(usuario.getEmail())).thenReturn(usuario);
        when(repository.buscarPorIdEUsuario(1L, 10L)).thenReturn(Optional.of(ordemServico));

        OrdemServico resultado = useCase.executar(1L, usuario.getEmail());

        assertSame(ordemServico, resultado);
    }

    @Test
    @DisplayName("Deve lancar excecao quando ordem do cliente nao for encontrada")
    void deveLancarExcecaoQuandoOrdemDoClienteNaoForEncontrada() {
        Usuario usuario = TestFixtures.usuario(10L);
        BuscarOrdemServicoClienteUseCase useCase = new BuscarOrdemServicoClienteUseCase(buscarUsuarioPorEmailUseCase, repository);

        when(buscarUsuarioPorEmailUseCase.executar(usuario.getEmail())).thenReturn(usuario);
        when(repository.buscarPorIdEUsuario(1L, 10L)).thenReturn(Optional.empty());

        EntityNotFoundException exception = assertThrows(
                EntityNotFoundException.class,
                () -> useCase.executar(1L, usuario.getEmail())
        );

        assertEquals("OS com id [1] e userId [10] não encontrada ou acesso negado", exception.getMessage());
    }

    @Test
    @DisplayName("Deve listar todas as ordens do cliente")
    void deveListarTodasAsOrdensDoCliente() {
        Usuario usuario = TestFixtures.usuario(10L);
        List<OrdemServico> ordens = List.of(
                TestFixtures.ordemServico(1L, StatusOrdemServico.RECEBIDA, TestFixtures.veiculo(1L, TestFixtures.cliente(1L, usuario))),
                TestFixtures.ordemServico(2L, StatusOrdemServico.EM_DIAGNOSTICO, TestFixtures.veiculo(2L, TestFixtures.cliente(2L, usuario)))
        );
        BuscarTodasOSClienteOrdemServicoUseCase useCase = new BuscarTodasOSClienteOrdemServicoUseCase(buscarUsuarioPorEmailUseCase, repository);

        when(buscarUsuarioPorEmailUseCase.executar(usuario.getEmail())).thenReturn(usuario);
        when(repository.buscarTodasOSCliente(10L)).thenReturn(ordens);

        List<OrdemServico> resultado = useCase.executar(usuario.getEmail());

        assertSame(ordens, resultado);
        assertEquals(2, resultado.size());
    }

    @Test
    @DisplayName("Deve consultar status da ordem")
    void deveConsultarStatusDaOrdem() {
        OrdemServico ordemServico = TestFixtures.ordemServico(
                1L,
                StatusOrdemServico.EM_EXECUCAO,
                TestFixtures.veiculo(1L, TestFixtures.cliente(1L, TestFixtures.usuario(1L)))
        );
        ConsultarStatusOrdemServicoUseCase useCase = new ConsultarStatusOrdemServicoUseCase(buscarOrdemServicoPorIdUseCase);

        when(buscarOrdemServicoPorIdUseCase.executar(1L)).thenReturn(ordemServico);

        StatusOrdemServico resultado = useCase.executar(1L);

        assertEquals(StatusOrdemServico.EM_EXECUCAO, resultado);
    }

    @Test
    @DisplayName("Deve listar ordens de servico")
    void deveListarOrdensDeServico() {
        List<OrdemServico> ordens = List.of(
                TestFixtures.ordemServico(1L, StatusOrdemServico.RECEBIDA, TestFixtures.veiculo(1L, TestFixtures.cliente(1L, TestFixtures.usuario(1L)))),
                TestFixtures.ordemServico(2L, StatusOrdemServico.FINALIZADA, TestFixtures.veiculo(2L, TestFixtures.cliente(2L, TestFixtures.usuario(2L))))
        );
        ListarOrdensServicoUseCase useCase = new ListarOrdensServicoUseCase(repository);

        when(repository.listarTodas()).thenReturn(ordens);

        List<OrdemServico> resultado = useCase.executar();

        assertSame(ordens, resultado);
    }

    @Test
    @DisplayName("Deve listar ordens ativas ordenadas")
    void deveListarOrdensAtivasOrdenadas() {
        List<OrdemServico> ordens = List.of(
                TestFixtures.ordemServico(1L, StatusOrdemServico.RECEBIDA, TestFixtures.veiculo(1L, TestFixtures.cliente(1L, TestFixtures.usuario(1L)))),
                TestFixtures.ordemServico(2L, StatusOrdemServico.EM_DIAGNOSTICO, TestFixtures.veiculo(2L, TestFixtures.cliente(2L, TestFixtures.usuario(2L))))
        );
        ListarOrdensServicoAtivasOrdenadasUseCase useCase = new ListarOrdensServicoAtivasOrdenadasUseCase(repository);

        when(repository.listarAtivasOrdenadas()).thenReturn(ordens);

        List<OrdemServico> resultado = useCase.executar();

        assertSame(ordens, resultado);
    }

    @Test
    @DisplayName("Deve listar tempo medio de servicos convertendo para duration")
    void deveListarTempoMedioDeServicosConvertendoParaDuration() {
        ListarTempoMedioServicosOrdemServicoUseCase useCase = new ListarTempoMedioServicosOrdemServicoUseCase(repository);

        when(repository.buscarTempoMedioPorServico()).thenReturn(List.of(
                new TempoMedioServico(1L, "Troca de óleo", 90.0)
        ));

        List<ServicoTempoMedioResponse> resultado = useCase.executar();

        assertEquals(1, resultado.size());
        assertEquals(1L, resultado.get(0).servicoId());
        assertEquals("Troca de óleo", resultado.get(0).nomeServico());
        assertEquals(Duration.ofSeconds(90), resultado.get(0).tempoMedioExecucao());
    }

    @Test
    @DisplayName("Deve deletar ordem de servico existente")
    void deveDeletarOrdemDeServicoExistente() {
        OrdemServico ordemServico = TestFixtures.ordemServico(
                1L,
                StatusOrdemServico.RECEBIDA,
                TestFixtures.veiculo(1L, TestFixtures.cliente(1L, TestFixtures.usuario(1L)))
        );
        DeletarOrdemServicoUseCase useCase = new DeletarOrdemServicoUseCase(buscarOrdemServicoPorIdUseCase, repository);

        when(buscarOrdemServicoPorIdUseCase.executar(1L)).thenReturn(ordemServico);

        useCase.executar(1L);

        verify(buscarOrdemServicoPorIdUseCase).executar(1L);
        verify(repository).deletar(1L);
    }
}
