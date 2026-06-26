package br.com.oficina48.domain.model;

import br.com.oficina48.domain.enums.Combustivel;
import br.com.oficina48.domain.enums.Cor;
import br.com.oficina48.domain.enums.StatusOrdemServico;
import br.com.oficina48.domain.enums.StatusSagaOrdemServico;
import br.com.oficina48.infrastructure.exception.BusinessException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class OrdemServicoTest {

    private OrdemServico ordem;
    private Veiculo veiculo;

    @BeforeEach
    void setup() {
        Cliente cliente = new Cliente(
                "João",
                "12345678909",
                "11999999999"
        );

        veiculo = new Veiculo(
                "Ford",
                "Ka",
                2018,
                "ABC-1234",
                Cor.PRETO,
                Combustivel.FLEX,
                60000,
                "12345678900",
                cliente
        );

        ordem = new OrdemServico();
        ordem.setVeiculo(veiculo);
        ordem.setStatus(StatusOrdemServico.RECEBIDA);
        ordem.setDataAbertura(LocalDateTime.now());
    }

    @Test
    void deveCalcularOrcamentoComServicosPecasEInsumos() {
        Servico servico = new Servico(
                "Troca de Óleo",
                "Troca simples",
                new BigDecimal("100.00")
        );

        Peca peca = new Peca(
                "Filtro",
                "FLT01",
                new BigDecimal("50.00"),
                10
        );

        Insumo insumo = new Insumo(
                "Óleo 5W30",
                "Litro",
                new BigDecimal("30.00"),
                new BigDecimal("20")
        );

        ordem.adicionarServico(servico, 2); // 200
        ordem.adicionarPeca(peca, 1);       // 50
        ordem.adicionarInsumo(insumo, new BigDecimal("3")); // 90

        BigDecimal total = ordem.calcularOrcamento();

        assertEquals(new BigDecimal("340.00"), total);
    }

    @Test
    void devePermitirEditarQuandoStatusPermitir() {
        Servico servico = new Servico(
                "Alinhamento",
                "Alinhamento simples",
                new BigDecimal("120.00")
        );

        ItemServico itemServico = new ItemServico(servico, 1, servico.getPrecoBase());

        ordem.editarCompleta(
                veiculo,
                "Observação atualizada",
                List.of(itemServico),
                List.of(),
                List.of()
        );

        assertEquals("Observação atualizada", ordem.getObservacoes());
        assertEquals(1, ordem.getItensServico().size());
    }

    @Test
    void deveLancarExcecaoAoEditarQuandoStatusNaoPermitir() {
        ordem.setStatus(StatusOrdemServico.EM_EXECUCAO);

        assertThrows(
                IllegalStateException.class,
                () -> ordem.editarCompleta(
                        veiculo,
                        "Teste",
                        List.of(),
                        List.of(),
                        List.of()
                )
        );
    }

    @Test
    void devePercorrerFluxoCompletoDeStatus() {
        assertEquals(StatusOrdemServico.RECEBIDA, ordem.getStatus());

        ordem.iniciarDiagnostico();
        assertEquals(StatusOrdemServico.EM_DIAGNOSTICO, ordem.getStatus());

        ordem.aguardarAprovacao();
        assertEquals(StatusOrdemServico.AGUARDANDO_APROVACAO, ordem.getStatus());

        ordem.iniciarExecucao();
        assertEquals(StatusOrdemServico.EM_EXECUCAO, ordem.getStatus());

        ordem.finalizar();
        assertEquals(StatusOrdemServico.FINALIZADA, ordem.getStatus());
        assertNotNull(ordem.getDataFechamento());

        ordem.entregar();
        assertEquals(StatusOrdemServico.ENTREGUE, ordem.getStatus());
    }

    @Test
    void naoDeveIniciarDiagnosticoSeNaoEstiverRecebida() {
        ordem.setStatus(StatusOrdemServico.EM_DIAGNOSTICO);

        assertThrows(
                BusinessException.class,
                ordem::iniciarDiagnostico
        );
    }

    @Test
    void naoDeveIniciarExecucaoSemAprovacao() {
        ordem.setStatus(StatusOrdemServico.EM_DIAGNOSTICO);

        assertThrows(
                BusinessException.class,
                ordem::iniciarExecucao
        );
    }

    @Test
    void naoDeveFinalizarSeNaoEstiverEmExecucao() {
        ordem.setStatus(StatusOrdemServico.AGUARDANDO_APROVACAO);

        assertThrows(
                BusinessException.class,
                ordem::finalizar
        );
    }

    @Test
    void deveAvancarStatusUsandoMetodoGenerico() {
        ordem.avancarStatus();
        assertEquals(StatusOrdemServico.EM_DIAGNOSTICO, ordem.getStatus());

        ordem.avancarStatus();
        assertEquals(StatusOrdemServico.AGUARDANDO_APROVACAO, ordem.getStatus());

        ordem.avancarStatus();
        assertEquals(StatusOrdemServico.EM_EXECUCAO, ordem.getStatus());

        ordem.avancarStatus();
        assertEquals(StatusOrdemServico.FINALIZADA, ordem.getStatus());

        ordem.avancarStatus();
        assertEquals(StatusOrdemServico.ENTREGUE, ordem.getStatus());
    }

    @Test
    void deveControlarEstadoTecnicoDaSagaSemAlterarEnumDaOs() {
        ordem.iniciarSagaDiagnostico("saga-1");
        assertEquals(StatusSagaOrdemServico.DIAGNOSTICO_SOLICITADO, ordem.getSagaStatus());

        ordem.marcarOrcamentoSolicitado("evt-1");
        assertEquals(StatusSagaOrdemServico.ORCAMENTO_SOLICITADO, ordem.getSagaStatus());
        assertEquals("evt-1", ordem.getUltimoEventoSagaIdProcessado());

        ordem.marcarExecucaoSolicitada("evt-2");
        assertEquals(StatusSagaOrdemServico.EXECUCAO_SOLICITADA, ordem.getSagaStatus());

        ordem.finalizarSaga("evt-3");
        assertEquals(StatusSagaOrdemServico.FINALIZADA, ordem.getSagaStatus());
        assertEquals(StatusOrdemServico.RECEBIDA, ordem.getStatus());
    }
}
