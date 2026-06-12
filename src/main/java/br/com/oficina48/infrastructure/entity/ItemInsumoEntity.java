package br.com.oficina48.infrastructure.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "item_insumo", schema = "ordem_servico")
public class ItemInsumoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "ordem_servico_id")
    private OrdemServicoEntity ordemServico;

    @ManyToOne(optional = false)
    @JoinColumn(name = "insumo_id")
    private InsumoEntity insumo;

    @Column(precision = 15, scale = 3)
    private BigDecimal quantidade;

    @Column(name = "valor_unitario", precision = 15, scale = 2)
    private BigDecimal valorUnitario;

    /* GETTERS / SETTERS */

    public Long getId() {
        return id;
    }

    public OrdemServicoEntity getOrdemServico() {
        return ordemServico;
    }

    public InsumoEntity getInsumo() {
        return insumo;
    }

    public BigDecimal getQuantidade() {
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

    public void setInsumo(InsumoEntity insumo) {
        this.insumo = insumo;
    }

    public void setQuantidade(BigDecimal quantidade) {
        this.quantidade = quantidade;
    }

    public void setValorUnitario(BigDecimal valorUnitario) {
        this.valorUnitario = valorUnitario;
    }
}
