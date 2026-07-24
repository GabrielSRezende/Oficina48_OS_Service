package br.com.oficina48.domain.model;

import br.com.oficina48.domain.enums.StatusOrdemServico;
import br.com.oficina48.infrastructure.exception.BusinessException;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class OrdemServicoTest {

    @Test
    void deveCriarCopiaComVeiculoEObservacoes() {
        OrdemServico original = new OrdemServico();
        Veiculo veiculo = new Veiculo();
        original.setVeiculo(veiculo);
        original.setObservacoes("obs");

        OrdemServico copia = new OrdemServico(original);

        assertSame(veiculo, copia.getVeiculo());
        assertEquals("obs", copia.getObservacoes());
    }

    @Test
    void deveEditarQuandoStatusPermitido() {
        OrdemServico ordem = ordem(StatusOrdemServico.RECEBIDA);
        Veiculo veiculo = new Veiculo();

        ordem.editar(veiculo, "nova");

        assertSame(veiculo, ordem.getVeiculo());
        assertEquals("nova", ordem.getObservacoes());
        assertNotNull(ordem.getDataUltimaAlteracao());
    }

    @Test
    void deveFalharAoEditarQuandoStatusInvalido() {
        OrdemServico ordem = ordem(StatusOrdemServico.FINALIZADA);
        Veiculo novoVeiculo = new Veiculo();

        assertThrows(IllegalStateException.class, () -> ordem.editar(novoVeiculo, "x"));
    }

    @Test
    void devePercorrerFluxoPrincipalDeStatus() {
        OrdemServico ordem = ordem(StatusOrdemServico.RECEBIDA);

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
    void deveAprovarOuRecusarOrcamento() {
        OrdemServico aprovada = ordem(StatusOrdemServico.AGUARDANDO_APROVACAO);
        aprovada.aprovarOrcamento();
        assertEquals(StatusOrdemServico.EM_EXECUCAO, aprovada.getStatus());

        OrdemServico recusada = ordem(StatusOrdemServico.AGUARDANDO_APROVACAO);
        recusada.recusarOrcamento();
        assertEquals(StatusOrdemServico.CANCELADA, recusada.getStatus());

        OrdemServico cancelada = ordem(StatusOrdemServico.AGUARDANDO_APROVACAO);
        cancelada.cancelar();
        assertEquals(StatusOrdemServico.CANCELADA, cancelada.getStatus());
    }

    @Test
    void deveFalharEmTransicoesInvalidas() {
        OrdemServico ordem = ordem(StatusOrdemServico.CANCELADA);

        assertThrows(BusinessException.class, ordem::iniciarDiagnostico);
        assertThrows(BusinessException.class, ordem::aguardarAprovacao);
        assertThrows(BusinessException.class, ordem::iniciarExecucao);
        assertThrows(BusinessException.class, ordem::finalizar);
        assertThrows(BusinessException.class, ordem::entregar);
        assertThrows(BusinessException.class, ordem::aprovarOrcamento);
        assertThrows(BusinessException.class, ordem::recusarOrcamento);
        assertThrows(BusinessException.class, ordem::cancelar);
    }

    @Test
    void deveConfigurarMotivoErroEDataDeReferencia() {
        OrdemServico ordem = ordem(StatusOrdemServico.RECEBIDA);
        LocalDateTime abertura = LocalDateTime.now().minusDays(2);
        ordem.setDataAbertura(abertura);

        ordem.setMotivoErro("INSUMOS_INSUFICIENTES");
        assertEquals("INSUMOS_INSUFICIENTES", ordem.getMotivoErro().name());

        ordem.setMotivoErro("");
        assertEquals(null, ordem.getMotivoErro());
        assertEquals(abertura, ordem.getDataUltimaAlteracaoOuAbertura());
    }

    private OrdemServico ordem(StatusOrdemServico status) {
        OrdemServico ordem = new OrdemServico();
        ordem.setStatus(status);
        ordem.setDataAbertura(LocalDateTime.now().minusHours(1));
        return ordem;
    }
}
