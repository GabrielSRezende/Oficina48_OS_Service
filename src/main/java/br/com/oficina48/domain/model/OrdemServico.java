package br.com.oficina48.domain.model;

import br.com.oficina48.domain.enums.*;
import br.com.oficina48.infrastructure.exception.BusinessException;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class OrdemServico {

    private Long id;
    private LocalDateTime dataAbertura;
    private LocalDateTime dataFechamento;
    private LocalDateTime dataUltimaAlteracao;
    private LocalDateTime deletedAt;
    private Veiculo veiculo;
    private StatusOrdemServico status;
    private String observacoes;
    private String sagaId;
    private MotivoErro motivoErro;
    private BigDecimal valorOrcamento;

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

    public LocalDateTime getDeletedAt() {
        return deletedAt;
    }

    public Veiculo getVeiculo() {
        return veiculo;
    }

    public String getSagaId() {
        return sagaId;
    }

    public StatusOrdemServico getStatus() {
        return status;
    }

    public String getObservacoes() {
        return observacoes;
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

    public void setDeletedAt(LocalDateTime deletedAt) {
        this.deletedAt = deletedAt;
    }

    public void setVeiculo(Veiculo veiculo) {
        this.veiculo = veiculo;
    }

    public void setSagaId(String sagaId) {
        this.sagaId = sagaId;
    }

    public void setStatus(StatusOrdemServico status) {
        this.status = status;
    }

    public void setObservacoes(String observacoes) {
        this.observacoes = observacoes;
    }

    public BigDecimal getValorOrcamento() {
        return valorOrcamento;
    }

    public void setValorOrcamento(BigDecimal valorOrcamento) {
        this.valorOrcamento = valorOrcamento;
    }

    public void editar(Veiculo veiculo, String observacoes) {
        if (!podeEditar()) {
            throw new IllegalStateException(
                    "Ordem de Serviço não pode ser editada no status " + status);
        }

        this.veiculo = veiculo;
        this.observacoes = observacoes;
        this.dataUltimaAlteracao = LocalDateTime.now();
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
    }

    public void finalizar() {
        if (status != StatusOrdemServico.EM_EXECUCAO) {
            throw new BusinessException("Só pode finalizar se estiver em execução");
        }
        status = StatusOrdemServico.FINALIZADA;
        this.dataUltimaAlteracao = LocalDateTime.now();
        this.dataFechamento = LocalDateTime.now();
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
        this.dataUltimaAlteracao = LocalDateTime.now();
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

    public MotivoErro getMotivoErro() {
        return motivoErro;
    }

    public void setMotivoErro(MotivoErro motivoErro) {
        this.motivoErro = motivoErro;
    }

    public void setMotivoErro(String motivoErroName) {
        if (motivoErroName == null || motivoErroName.isBlank()) {
            this.motivoErro = null;
            return;
        }

        this.motivoErro = MotivoErroExecution.valueOf(motivoErroName.trim().toUpperCase());
    }
}
