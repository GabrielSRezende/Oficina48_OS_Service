package br.com.oficina48.domain.model;

import br.com.oficina48.domain.enums.StatusOrdemServico;
import br.com.oficina48.domain.enums.StatusSagaOrdemServico;
import br.com.oficina48.infrastructure.exception.BusinessException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class OrdemServico {

    private Long id;
    private LocalDateTime dataAbertura;
    private LocalDateTime dataFechamento;
    private LocalDateTime dataUltimaAlteracao;
    private Veiculo veiculo;
    private StatusOrdemServico status;
    private String observacoes;
    private String sagaId;
    private StatusSagaOrdemServico sagaStatus = StatusSagaOrdemServico.PENDENTE;
    private String ultimoEventoSagaIdProcessado;
    private String motivoFalhaSaga;

    private List<ItemServico> itensServico = new ArrayList<>();
    private List<ItemPeca> itensPeca = new ArrayList<>();
    private List<ItemInsumo> itensInsumo = new ArrayList<>();

    public Long getId() {
        return id;
    }

    public LocalDateTime getDataAbertura() {
        return dataAbertura;
    }

    public LocalDateTime getDataFechamento() {
        return dataFechamento;
    }

    public LocalDateTime getDataUltimaAlteracao() {
        return dataUltimaAlteracao;
    }

    public Veiculo getVeiculo() {
        return veiculo;
    }

    public StatusOrdemServico getStatus() {
        return status;
    }

    public String getObservacoes() {
        return observacoes;
    }

    public String getSagaId() {
        return sagaId;
    }

    public StatusSagaOrdemServico getSagaStatus() {
        return sagaStatus;
    }

    public String getUltimoEventoSagaIdProcessado() {
        return ultimoEventoSagaIdProcessado;
    }

    public String getMotivoFalhaSaga() {
        return motivoFalhaSaga;
    }

    public List<ItemServico> getItensServico() {
        return itensServico;
    }

    public List<ItemPeca> getItensPeca() {
        return itensPeca;
    }

    public List<ItemInsumo> getItensInsumo() {
        return itensInsumo;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setDataAbertura(LocalDateTime dataAbertura) {
        this.dataAbertura = dataAbertura;
    }

    public void setDataFechamento(LocalDateTime dataFechamento) {
        this.dataFechamento = dataFechamento;
    }

    public void setDataUltimaAlteracao(LocalDateTime dataUltimaAlteracao) {
        this.dataUltimaAlteracao = dataUltimaAlteracao;
    }

    public void setVeiculo(Veiculo veiculo) {
        this.veiculo = veiculo;
    }

    public void setStatus(StatusOrdemServico status) {
        this.status = status;
    }

    public void setObservacoes(String observacoes) {
        this.observacoes = observacoes;
    }

    public void setSagaId(String sagaId) {
        this.sagaId = sagaId;
    }

    public void setSagaStatus(StatusSagaOrdemServico sagaStatus) {
        this.sagaStatus = sagaStatus;
    }

    public void setUltimoEventoSagaIdProcessado(String ultimoEventoSagaIdProcessado) {
        this.ultimoEventoSagaIdProcessado = ultimoEventoSagaIdProcessado;
    }

    public void setMotivoFalhaSaga(String motivoFalhaSaga) {
        this.motivoFalhaSaga = motivoFalhaSaga;
    }

    public void setItensServico(List<ItemServico> itensServico) {
        this.itensServico = itensServico;
    }

    public void setItensPeca(List<ItemPeca> itensPeca) {
        this.itensPeca = itensPeca;
    }

    public void setItensInsumo(List<ItemInsumo> itensInsumo) {
        this.itensInsumo = itensInsumo;
    }

    public BigDecimal calcularOrcamento() {
        return calcularServicos()
                .add(calcularPecas())
                .add(calcularInsumos());
    }

    private BigDecimal calcularServicos() {
        return itensServico.stream()
                .map(ItemServico::calcularTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal calcularPecas() {
        return itensPeca.stream()
                .map(ItemPeca::calcularTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal calcularInsumos() {
        return itensInsumo.stream()
                .map(ItemInsumo::calcularTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public void adicionarServico(Servico servico, int quantidade) {
        itensServico.add(new ItemServico(servico, quantidade, servico.getPrecoBase()));
    }

    public void adicionarPeca(Peca peca, int quantidade) {
        itensPeca.add(new ItemPeca(peca, quantidade, peca.getPreco()));
    }

    public void adicionarInsumo(Insumo insumo, BigDecimal quantidade) {
        itensInsumo.add(new ItemInsumo(insumo, quantidade, insumo.getPrecoUnitario()));
    }

    public void editarCompleta(
            Veiculo veiculo,
            String observacoes,
            List<ItemServico> servicos,
            List<ItemPeca> pecas,
            List<ItemInsumo> insumos) {
        if (!podeEditar()) {
            throw new IllegalStateException(
                    "Ordem de Serviço não pode ser editada no status " + status);
        }

        this.veiculo = veiculo;
        this.observacoes = observacoes;

        this.itensServico.clear();
        this.itensServico.addAll(servicos);

        this.itensPeca.clear();
        this.itensPeca.addAll(pecas);

        this.itensInsumo.clear();
        this.itensInsumo.addAll(insumos);
    }

    private boolean podeEditar() {
        return status == StatusOrdemServico.RECEBIDA
                || status == StatusOrdemServico.EM_DIAGNOSTICO;
    }

    public void iniciarDiagnostico() {
        if (status != StatusOrdemServico.RECEBIDA) {
            throw new BusinessException("Só pode iniciar diagnóstico se estiver RECEBIDA");
        }
        status = StatusOrdemServico.EM_DIAGNOSTICO;
        this.dataUltimaAlteracao = LocalDateTime.now();
    }

    public void aguardarAprovacao() {
        if (status != StatusOrdemServico.EM_DIAGNOSTICO) {
            throw new BusinessException("Só pode aguardar aprovação após diagnóstico");
        }
        status = StatusOrdemServico.AGUARDANDO_APROVACAO;
        this.dataUltimaAlteracao = LocalDateTime.now();
    }

    public void iniciarExecucao() {
        if (status != StatusOrdemServico.AGUARDANDO_APROVACAO) {
            throw new BusinessException("Só pode iniciar execução após aprovação");
        }
        status = StatusOrdemServico.EM_EXECUCAO;
        this.dataUltimaAlteracao = LocalDateTime.now();
        this.itensServico.forEach(ItemServico::iniciarExecucao);
    }

    public void finalizar() {
        if (status != StatusOrdemServico.EM_EXECUCAO) {
            throw new BusinessException("Só pode finalizar se estiver em execução");
        }
        status = StatusOrdemServico.FINALIZADA;
        this.dataUltimaAlteracao = LocalDateTime.now();
        this.dataFechamento = LocalDateTime.now();
        this.itensServico.forEach(ItemServico::finalizarExecucao);
    }

    public void entregar() {
        if (status != StatusOrdemServico.FINALIZADA) {
            throw new BusinessException("Só pode entregar após finalização");
        }
        status = StatusOrdemServico.ENTREGUE;
        this.dataUltimaAlteracao = LocalDateTime.now();
    }

    public void avancarStatus() {
        switch (status) {
            case RECEBIDA -> iniciarDiagnostico();
            case EM_DIAGNOSTICO -> aguardarAprovacao();
            case AGUARDANDO_APROVACAO -> iniciarExecucao();
            case EM_EXECUCAO -> finalizar();
            case FINALIZADA -> entregar();
            default -> throw new IllegalStateException("Não é possível avançar");
        }
    }

    public void aprovarOrcamento() {
        if (status != StatusOrdemServico.AGUARDANDO_APROVACAO) {
            throw new BusinessException("Só pode informar aprovação após aguardar aprovação");
        }
        status = StatusOrdemServico.EM_EXECUCAO;
        this.itensServico.forEach(ItemServico::iniciarExecucao);
    }

    public void recusarOrcamento() {
        if (status != StatusOrdemServico.AGUARDANDO_APROVACAO) {
            throw new BusinessException("Só pode recusar orçamento após aguardar aprovação");
        }
        status = StatusOrdemServico.RECEBIDA;
        this.dataUltimaAlteracao = LocalDateTime.now();
    }

    public void cancelar() {

        if (status != StatusOrdemServico.AGUARDANDO_APROVACAO) {
            throw new BusinessException(
                    "Só pode cancelar uma OS aguardando aprovação");
        }

        status = StatusOrdemServico.CANCELADA;
        this.dataUltimaAlteracao = LocalDateTime.now();
    }

    public void iniciarSagaDiagnostico(String sagaId) {
        this.sagaId = sagaId;
        this.sagaStatus = StatusSagaOrdemServico.DIAGNOSTICO_SOLICITADO;
        this.ultimoEventoSagaIdProcessado = null;
        this.motivoFalhaSaga = null;
    }

    public void marcarOrcamentoSolicitado(String eventId) {
        registrarEventoSagaProcessado(eventId);
        this.sagaStatus = StatusSagaOrdemServico.ORCAMENTO_SOLICITADO;
        this.motivoFalhaSaga = null;
    }

    public void marcarExecucaoSolicitada(String eventId) {
        registrarEventoSagaProcessado(eventId);
        this.sagaStatus = StatusSagaOrdemServico.EXECUCAO_SOLICITADA;
        this.motivoFalhaSaga = null;
    }

    public void finalizarSaga(String eventId) {
        registrarEventoSagaProcessado(eventId);
        this.sagaStatus = StatusSagaOrdemServico.FINALIZADA;
        this.motivoFalhaSaga = null;
    }

    public void cancelarSaga(String eventId, String motivo) {
        registrarEventoSagaProcessado(eventId);
        this.sagaStatus = StatusSagaOrdemServico.CANCELADA;
        this.motivoFalhaSaga = motivo;
    }

    public void marcarSagaComFalha(String motivo) {
        this.sagaStatus = StatusSagaOrdemServico.FALHA;
        this.motivoFalhaSaga = motivo;
    }

    public boolean possuiEventoSagaDuplicado(String eventId) {
        return eventId != null && Objects.equals(eventId, ultimoEventoSagaIdProcessado);
    }

    public boolean estaNaEtapaSaga(StatusSagaOrdemServico statusEsperado) {
        return sagaStatus == statusEsperado;
    }

    private void registrarEventoSagaProcessado(String eventId) {
        this.ultimoEventoSagaIdProcessado = eventId;
    }
}
