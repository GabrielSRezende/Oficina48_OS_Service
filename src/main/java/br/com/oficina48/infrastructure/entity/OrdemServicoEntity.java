package br.com.oficina48.infrastructure.entity;

import br.com.oficina48.domain.enums.StatusOrdemServico;
import br.com.oficina48.domain.enums.StatusSagaOrdemServico;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "ordem_servico", schema = "ordem_servico")
public class OrdemServicoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "veiculo_id")
    private VeiculoEntity veiculo;

    @OneToMany(
            mappedBy = "ordemServico",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<ItemServicoEntity> itensServico = new ArrayList<>();

    @OneToMany(
            mappedBy = "ordemServico",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<ItemPecaEntity> itensPeca = new ArrayList<>();

    @OneToMany(
            mappedBy = "ordemServico",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<ItemInsumoEntity> itensInsumo = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    private StatusOrdemServico status;

    private String observacoes;

    @Column(name = "saga_id")
    private String sagaId;

    @Enumerated(EnumType.STRING)
    @Column(name = "saga_status")
    private StatusSagaOrdemServico sagaStatus;

    @Column(name = "ultimo_evento_saga_id_processado")
    private String ultimoEventoSagaIdProcessado;

    @Column(name = "motivo_falha_saga")
    private String motivoFalhaSaga;

    @Column(name = "data_abertura", nullable = false)
    private LocalDateTime dataAbertura;

    @Column(name = "data_fechamento")
    private LocalDateTime dataFechamento;

    @Column(name = "data_ultima_alteracao")
    private LocalDateTime dataUltimaAlteracao;

    @Column(name = "valor_orcamento", precision = 15, scale = 2)
    private BigDecimal valorOrcamento;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    public Long getId() {
        return id;
    }

    public VeiculoEntity getVeiculo() {
        return veiculo;
    }

    public List<ItemServicoEntity> getItensServico() {
        return itensServico;
    }

    public List<ItemPecaEntity> getItensPeca() {
        return itensPeca;
    }

    public List<ItemInsumoEntity> getItensInsumo() {
        return itensInsumo;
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

    public LocalDateTime getDataAbertura() {
        return dataAbertura;
    }

    public LocalDateTime getDataFechamento() {
        return dataFechamento;
    }

    public LocalDateTime getDataUltimaAlteracao() {
        return dataUltimaAlteracao;
    }

    public BigDecimal getValorOrcamento() {
        return valorOrcamento;
    }
    
    public LocalDateTime getDeletedAt() {
        return deletedAt;
    }
        
    public void setId(Long id) {
        this.id = id;
    }

    public void setVeiculo(VeiculoEntity veiculo) {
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

    public void setDataAbertura(LocalDateTime dataAbertura) {
        this.dataAbertura = dataAbertura;
    }

    public void setDataFechamento(LocalDateTime dataFechamento) {
        this.dataFechamento = dataFechamento;
    }

    public void setDataUltimaAlteracao(LocalDateTime dataUltimaAlteracao) {
        this.dataUltimaAlteracao = dataUltimaAlteracao;
    }

    public void setValorOrcamento(BigDecimal valorOrcamento) {
        this.valorOrcamento = valorOrcamento;
    }

    public void setDeletedAt(LocalDateTime deletedAt) {
        this.deletedAt = deletedAt;
    }
}
