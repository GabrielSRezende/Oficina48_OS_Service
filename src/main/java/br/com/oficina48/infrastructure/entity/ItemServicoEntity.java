package br.com.oficina48.infrastructure.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "item_servico", schema = "ordem_servico")
public class ItemServicoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "ordem_servico_id")
    private OrdemServicoEntity ordemServico;

    @ManyToOne(optional = false)
    @JoinColumn(name = "servico_id")
    private ServicoEntity servico;

    private Integer quantidade;

    @Column(name = "valor_unitario", precision = 15, scale = 2)
    private BigDecimal valorUnitario;

    private LocalDateTime inicioExecucao;
    private LocalDateTime fimExecucao;

    public Long getId() {
        return id;
    }

    public OrdemServicoEntity getOrdemServico() {
        return ordemServico;
    }

    public ServicoEntity getServico() {
        return servico;
    }

    public Integer getQuantidade() {
        return quantidade;
    }

    public BigDecimal getValorUnitario() {
        return valorUnitario;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setOrdemServico(OrdemServicoEntity ordemServico) {
        this.ordemServico = ordemServico;
    }

    public void setServico(ServicoEntity servico) {
        this.servico = servico;
    }

    public void setQuantidade(Integer quantidade) {
        this.quantidade = quantidade;
    }

    public void setValorUnitario(BigDecimal valorUnitario) {
        this.valorUnitario = valorUnitario;
    }
}
