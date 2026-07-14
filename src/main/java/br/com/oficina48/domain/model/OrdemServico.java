package br.com.oficina48.domain.model;

import br.com.oficina48.domain.enums.*;
import br.com.oficina48.infrastructure.exception.BusinessException;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Setter
@Getter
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

    public OrdemServico() {
    }

    //CRIAR COPIA
    public OrdemServico (OrdemServico other) {
        this.dataAbertura = other.dataAbertura;
        this.dataFechamento = other.dataFechamento;
        this.dataUltimaAlteracao = other.dataUltimaAlteracao;
        this.veiculo = other.veiculo;
        this.observacoes = other.observacoes;
        this.motivoErro = other.motivoErro;
    }

    public void editar(Veiculo veiculo, String observacoes) {
        if (!podeEditar()) {
            throw new IllegalStateException("Ordem de Serviço não pode ser editada no status " + status);
        }
        this.veiculo = veiculo;
        this.observacoes = observacoes;
        this.dataUltimaAlteracao = LocalDateTime.now();
    }

    private boolean podeEditar() {
        return this.isRecebida() || this.isEmDiagnostico();
    }

    public void iniciarDiagnostico() {
        if (!this.isRecebida()) {
            throw new BusinessException("Só pode iniciar diagnóstico se estiver RECEBIDA");
        }
        this.status = StatusOrdemServico.EM_DIAGNOSTICO;
        this.dataUltimaAlteracao = LocalDateTime.now();
    }

    public void aguardarAprovacao() {
        if (!this.isEmDiagnostico()) {
            throw new BusinessException("Só pode aguardar aprovação após diagnóstico");
        }
        this.status = StatusOrdemServico.AGUARDANDO_APROVACAO;
        this.dataUltimaAlteracao = LocalDateTime.now();
    }

    public void iniciarExecucao() {
        if (!this.isAguardandoAprovacao()) {
            throw new BusinessException("Só pode iniciar execução após aprovação");
        }
        this.status = StatusOrdemServico.EM_EXECUCAO;
        this.dataUltimaAlteracao = LocalDateTime.now();
    }

    public void finalizar() {
        if (!this.isEmExecucao()) {
            throw new BusinessException("Só pode finalizar se estiver em execução");
        }
        this.status = StatusOrdemServico.FINALIZADA;
        this.dataUltimaAlteracao = LocalDateTime.now();
        this.dataFechamento = LocalDateTime.now();
    }

    public void entregar() {
        if (!this.isFinalizada()) {
            throw new BusinessException("Só pode entregar após finalização");
        }
        status = StatusOrdemServico.ENTREGUE;
        this.dataUltimaAlteracao = LocalDateTime.now();
    }

    public void aprovarOrcamento() {
        if (!this.isAguardandoAprovacao()) {
            throw new BusinessException("Só pode informar aprovação após aguardar aprovação");
        }
        status = StatusOrdemServico.EM_EXECUCAO;
        this.dataUltimaAlteracao = LocalDateTime.now();
    }

    public void recusarOrcamento() {
        if (!this.isAguardandoAprovacao()) {
            throw new BusinessException("Só pode recusar orçamento após aguardar aprovação");
        }
        this.status = StatusOrdemServico.CANCELADA;
        this.dataUltimaAlteracao = LocalDateTime.now();
    }

    public void cancelar() {

        if (!this.isAguardandoAprovacao()) {
            throw new BusinessException("Só pode cancelar uma OS aguardando aprovação");
        }

        status = StatusOrdemServico.CANCELADA;
        this.dataUltimaAlteracao = LocalDateTime.now();
    }

    public void setMotivoErro(String motivoErroName) {
        if (motivoErroName == null || motivoErroName.isBlank()) {
            this.motivoErro = null;
            return;
        }

        this.motivoErro = MotivoErroExecution.valueOf(motivoErroName.trim().toUpperCase());
    }

    public LocalDateTime getDataUltimaAlteracaoOuAbertura() {
        return this.dataUltimaAlteracao == null ? this.dataAbertura : this.dataUltimaAlteracao;
    }

    private boolean isRecebida() {
        return this.status.equals(StatusOrdemServico.RECEBIDA);
    }

    private boolean isEmDiagnostico() {
        return this.status.equals(StatusOrdemServico.EM_DIAGNOSTICO);
    }

    private boolean isAguardandoAprovacao() {
        return this.status.equals(StatusOrdemServico.AGUARDANDO_APROVACAO);
    }

    private boolean isEmExecucao() {
        return this.status.equals(StatusOrdemServico.EM_EXECUCAO);
    }

    private boolean isFinalizada() {
        return this.status.equals(StatusOrdemServico.FINALIZADA);
    }

    private boolean isEntregue() {
        return this.status.equals(StatusOrdemServico.ENTREGUE);
    }

    private boolean isCancelada() {
        return this.status.equals(StatusOrdemServico.CANCELADA);
    }
}
