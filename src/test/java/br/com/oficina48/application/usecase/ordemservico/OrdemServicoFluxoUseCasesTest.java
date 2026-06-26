package br.com.oficina48.application.usecase.ordemservico;

import br.com.oficina48.TestFixtures;
import br.com.oficina48.domain.enums.StatusOrdemServico;
import br.com.oficina48.domain.enums.StatusSagaOrdemServico;
import br.com.oficina48.domain.model.OrdemServico;
import br.com.oficina48.domain.repository.OrdemServicoRepository;
import br.com.oficina48.infrastructure.messaging.event.DiagnosticoFinalizadoEvent;
import br.com.oficina48.infrastructure.messaging.event.DiagnosticoSolicitadoEvent;
import br.com.oficina48.infrastructure.messaging.event.ExecucaoFinalizadaEvent;
import br.com.oficina48.infrastructure.messaging.event.ExecucaoSolicitadaEvent;
import br.com.oficina48.infrastructure.messaging.event.OrcamentoAprovadoEvent;
import br.com.oficina48.infrastructure.messaging.event.OrcamentoSolicitadoEvent;
import br.com.oficina48.infrastructure.messaging.producer.SqsProducer;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrdemServicoFluxoUseCasesTest {

    @Mock
    private OrdemServicoRepository repository;

    @Mock
    private BuscarOrdemServicoPorIdUseCase buscarOrdemServicoPorIdUseCase;

    @Mock
    private SqsProducer sqsProducer;

    @Test
    @DisplayName("Deve iniciar diagnostico e publicar evento")
    void deveIniciarDiagnosticoEPublicarEvento() {
        OrdemServico ordemServico = TestFixtures.ordemServico(
                1L,
                StatusOrdemServico.RECEBIDA,
                TestFixtures.veiculo(1L, TestFixtures.cliente(1L, TestFixtures.usuario(1L)))
        );
        ordemServico.adicionarServico(TestFixtures.servico(10L), 2);
        ordemServico.adicionarPeca(TestFixtures.peca(20L), 1);
        ordemServico.adicionarInsumo(TestFixtures.insumo(30L), new BigDecimal("3.5"));
        IniciarDiagnosticoOrdemServicoUseCase useCase = new IniciarDiagnosticoOrdemServicoUseCase(
                repository,
                buscarOrdemServicoPorIdUseCase,
                sqsProducer
        );

        when(buscarOrdemServicoPorIdUseCase.executar(1L)).thenReturn(ordemServico);
        when(repository.salvar(ordemServico)).thenReturn(ordemServico);

        useCase.executar(1L);

        assertEquals(StatusOrdemServico.EM_DIAGNOSTICO, ordemServico.getStatus());
        assertEquals(StatusSagaOrdemServico.DIAGNOSTICO_SOLICITADO, ordemServico.getSagaStatus());
        assertNotNull(ordemServico.getSagaId());
        verify(repository).salvar(ordemServico);

        ArgumentCaptor<DiagnosticoSolicitadoEvent> eventCaptor = ArgumentCaptor.forClass(DiagnosticoSolicitadoEvent.class);
        verify(sqsProducer).enviarDiagnosticoSolicitado(eventCaptor.capture());
        DiagnosticoSolicitadoEvent event = eventCaptor.getValue();
        assertEquals(ordemServico.getSagaId(), event.sagaId());
        assertNotNull(event.eventId());
        assertEquals(1L, event.ordemServicoId());
        assertEquals(1L, event.veiculoId());
        assertEquals(1, event.servicos().size());
        assertEquals(1, event.pecas().size());
        assertEquals(1, event.insumos().size());
    }

    @Test
    @DisplayName("Deve aguardar aprovacao")
    void deveAguardarAprovacao() {
        OrdemServico ordemServico = TestFixtures.ordemServico(
                1L,
                StatusOrdemServico.EM_DIAGNOSTICO,
                TestFixtures.veiculo(1L, TestFixtures.cliente(1L, TestFixtures.usuario(1L)))
        );
        AguardarAprovacaoOrdemServicoUseCase useCase = new AguardarAprovacaoOrdemServicoUseCase(repository, buscarOrdemServicoPorIdUseCase);

        when(buscarOrdemServicoPorIdUseCase.executar(1L)).thenReturn(ordemServico);
        when(repository.salvar(ordemServico)).thenReturn(ordemServico);

        useCase.executar(1L);

        assertEquals(StatusOrdemServico.AGUARDANDO_APROVACAO, ordemServico.getStatus());
        verify(repository).salvar(ordemServico);
    }

    @Test
    @DisplayName("Deve finalizar diagnostico e publicar orcamento")
    void deveFinalizarDiagnosticoEPublicarOrcamento() {
        OrdemServico ordemServico = TestFixtures.ordemServico(
                1L,
                StatusOrdemServico.EM_DIAGNOSTICO,
                TestFixtures.veiculo(1L, TestFixtures.cliente(1L, TestFixtures.usuario(1L)))
        );
        ordemServico.adicionarServico(TestFixtures.servico(10L), 2);
        ordemServico.adicionarPeca(TestFixtures.peca(20L), 1);
        ordemServico.adicionarInsumo(TestFixtures.insumo(30L), new BigDecimal("3.5"));
        ordemServico.setSagaId("saga-1");
        ordemServico.setSagaStatus(StatusSagaOrdemServico.DIAGNOSTICO_SOLICITADO);
        FinalizarDiagnosticoOrdemServicoUseCase useCase = new FinalizarDiagnosticoOrdemServicoUseCase(
                repository,
                buscarOrdemServicoPorIdUseCase,
                sqsProducer
        );

        when(buscarOrdemServicoPorIdUseCase.executar(1L)).thenReturn(ordemServico);
        when(repository.salvar(ordemServico)).thenReturn(ordemServico);

        useCase.executar(new DiagnosticoFinalizadoEvent("saga-1", "evt-1", LocalDateTime.now(), 1L));

        assertEquals(StatusOrdemServico.AGUARDANDO_APROVACAO, ordemServico.getStatus());
        assertEquals(StatusSagaOrdemServico.ORCAMENTO_SOLICITADO, ordemServico.getSagaStatus());
        assertEquals("evt-1", ordemServico.getUltimoEventoSagaIdProcessado());
        verify(repository).salvar(ordemServico);

        ArgumentCaptor<OrcamentoSolicitadoEvent> eventCaptor = ArgumentCaptor.forClass(OrcamentoSolicitadoEvent.class);
        verify(sqsProducer).enviarOrcamentoSolicitado(eventCaptor.capture());
        OrcamentoSolicitadoEvent event = eventCaptor.getValue();
        assertEquals("saga-1", event.sagaId());
        assertNotNull(event.eventId());
        assertEquals(1L, event.ordemServicoId());
        assertEquals(1, event.servicos().size());
        assertEquals(1, event.pecas().size());
        assertEquals(1, event.insumos().size());
        assertNotNull(event.valorTotal());
    }

    @Test
    @DisplayName("Deve aprovar orcamento e publicar execucao solicitada")
    void deveAprovarOrcamentoEPublicarExecucaoSolicitada() {
        OrdemServico ordemServico = TestFixtures.ordemServico(
                1L,
                StatusOrdemServico.AGUARDANDO_APROVACAO,
                TestFixtures.veiculo(1L, TestFixtures.cliente(1L, TestFixtures.usuario(1L)))
        );
        ordemServico.adicionarServico(TestFixtures.servico(10L), 2);
        ordemServico.setSagaId("saga-1");
        ordemServico.setSagaStatus(StatusSagaOrdemServico.ORCAMENTO_SOLICITADO);
        AprovarOrcamentoOdemServicoUseCase useCase = new AprovarOrcamentoOdemServicoUseCase(
                repository,
                buscarOrdemServicoPorIdUseCase,
                sqsProducer
        );

        when(buscarOrdemServicoPorIdUseCase.executar(1L)).thenReturn(ordemServico);
        when(repository.salvar(ordemServico)).thenReturn(ordemServico);

        useCase.executar(new OrcamentoAprovadoEvent("saga-1", "evt-2", LocalDateTime.now(), 1L));

        assertEquals(StatusOrdemServico.EM_EXECUCAO, ordemServico.getStatus());
        assertEquals(StatusSagaOrdemServico.EXECUCAO_SOLICITADA, ordemServico.getSagaStatus());
        assertEquals("evt-2", ordemServico.getUltimoEventoSagaIdProcessado());
        verify(repository).salvar(ordemServico);

        ArgumentCaptor<ExecucaoSolicitadaEvent> eventCaptor = ArgumentCaptor.forClass(ExecucaoSolicitadaEvent.class);
        verify(sqsProducer).enviarExecucaoSolicitada(eventCaptor.capture());
        assertEquals("saga-1", eventCaptor.getValue().sagaId());
        assertNotNull(eventCaptor.getValue().eventId());
        assertEquals(1L, eventCaptor.getValue().ordemServicoId());
    }

    @Test
    @DisplayName("Deve recusar orcamento e voltar para recebida")
    void deveRecusarOrcamentoEVoltarParaRecebida() {
        OrdemServico ordemServico = TestFixtures.ordemServico(
                1L,
                StatusOrdemServico.AGUARDANDO_APROVACAO,
                TestFixtures.veiculo(1L, TestFixtures.cliente(1L, TestFixtures.usuario(1L)))
        );
        ordemServico.setSagaId("saga-1");
        ordemServico.setSagaStatus(StatusSagaOrdemServico.ORCAMENTO_SOLICITADO);
        RecusarOrcamentoOrdemServicoUseCase useCase = new RecusarOrcamentoOrdemServicoUseCase(repository, buscarOrdemServicoPorIdUseCase);

        when(buscarOrdemServicoPorIdUseCase.executar(1L)).thenReturn(ordemServico);
        when(repository.salvar(ordemServico)).thenReturn(ordemServico);

        useCase.executar(1L);

        assertEquals(StatusOrdemServico.RECEBIDA, ordemServico.getStatus());
        assertEquals(StatusSagaOrdemServico.CANCELADA, ordemServico.getSagaStatus());
        verify(repository).salvar(ordemServico);
    }

    @Test
    @DisplayName("Deve cancelar ordem de servico")
    void deveCancelarOrdemDeServico() {
        OrdemServico ordemServico = TestFixtures.ordemServico(
                1L,
                StatusOrdemServico.AGUARDANDO_APROVACAO,
                TestFixtures.veiculo(1L, TestFixtures.cliente(1L, TestFixtures.usuario(1L)))
        );
        CancelarOrdemServicoUseCase useCase = new CancelarOrdemServicoUseCase(repository, buscarOrdemServicoPorIdUseCase);

        when(buscarOrdemServicoPorIdUseCase.executar(1L)).thenReturn(ordemServico);
        when(repository.salvar(ordemServico)).thenReturn(ordemServico);

        useCase.executar(1L);

        assertEquals(StatusOrdemServico.CANCELADA, ordemServico.getStatus());
        verify(repository).salvar(ordemServico);
    }

    @Test
    @DisplayName("Deve finalizar ordem de servico")
    void deveFinalizarOrdemDeServico() {
        OrdemServico ordemServico = TestFixtures.ordemServico(
                1L,
                StatusOrdemServico.EM_EXECUCAO,
                TestFixtures.veiculo(1L, TestFixtures.cliente(1L, TestFixtures.usuario(1L)))
        );
        ordemServico.adicionarServico(TestFixtures.servico(10L), 2);
        ordemServico.setSagaId("saga-1");
        ordemServico.setSagaStatus(StatusSagaOrdemServico.EXECUCAO_SOLICITADA);
        FinalizarOrdemServicoUseCase useCase = new FinalizarOrdemServicoUseCase(repository, buscarOrdemServicoPorIdUseCase);

        when(buscarOrdemServicoPorIdUseCase.executar(1L)).thenReturn(ordemServico);
        when(repository.salvar(ordemServico)).thenReturn(ordemServico);

        useCase.executar(new ExecucaoFinalizadaEvent("saga-1", "evt-3", LocalDateTime.now(), 1L));

        assertEquals(StatusOrdemServico.FINALIZADA, ordemServico.getStatus());
        assertEquals(StatusSagaOrdemServico.FINALIZADA, ordemServico.getSagaStatus());
        assertNotNull(ordemServico.getDataFechamento());
        verify(repository).salvar(ordemServico);
    }

    @Test
    @DisplayName("Deve entregar ordem de servico")
    void deveEntregarOrdemDeServico() {
        OrdemServico ordemServico = TestFixtures.ordemServico(
                1L,
                StatusOrdemServico.FINALIZADA,
                TestFixtures.veiculo(1L, TestFixtures.cliente(1L, TestFixtures.usuario(1L)))
        );
        EntregarOrdemServicoUseCase useCase = new EntregarOrdemServicoUseCase(repository, buscarOrdemServicoPorIdUseCase);

        when(buscarOrdemServicoPorIdUseCase.executar(1L)).thenReturn(ordemServico);
        when(repository.salvar(ordemServico)).thenReturn(ordemServico);

        useCase.executar(1L);

        assertEquals(StatusOrdemServico.ENTREGUE, ordemServico.getStatus());
        verify(repository).salvar(ordemServico);
    }
}
