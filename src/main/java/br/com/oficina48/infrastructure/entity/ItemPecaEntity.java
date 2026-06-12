package br.com.oficina48.infrastructure.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "item_peca", schema = "ordem_servico")
public class ItemPecaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "ordem_servico_id")
    private OrdemServicoEntity ordemServico;

    @ManyToOne(optional = false)
    @JoinColumn(name = "peca_id")
    private PecaEntity peca;

    private Integer quantidade;

    @Column(name = "valor_unitario", precision = 15, scale = 2)
    private BigDecimal valorUnitario;

    /* GETTERS / SETTERS */

    public Long getId() {
        return id;
    }

    public OrdemServicoEntity getOrdemServico() {
        return ordemServico;
    }

    public PecaEntity getPeca() {
        return peca;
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

    public void setPeca(PecaEntity peca) {
        this.peca = peca;
    }

    public void setQuantidade(Integer quantidade) {
        this.quantidade = quantidade;
    }

    public void setValorUnitario(BigDecimal valorUnitario) {
        this.valorUnitario = valorUnitario;
    }
}
