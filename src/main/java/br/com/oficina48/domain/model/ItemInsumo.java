package br.com.oficina48.domain.model;

import java.math.BigDecimal;

public class ItemInsumo {

    private Long id;
    private Insumo insumo;
    private BigDecimal quantidade;
    private BigDecimal valorUnitario;

    public ItemInsumo(Insumo insumo, BigDecimal quantidade, BigDecimal valorUnitario) {
        this.insumo = insumo;
        this.quantidade = quantidade;
        this.valorUnitario = valorUnitario;
    }

    public BigDecimal calcularTotal() {
        return valorUnitario.multiply(quantidade);
    }

    public Insumo getInsumo() {
        return insumo;
    }

    public BigDecimal getQuantidade() {
        return quantidade;
    }

    public BigDecimal getValorUnitario() {
        return valorUnitario;
    }

    public void setInsumo(Insumo insumo) {
        this.insumo = insumo;
    }

    public void setQuantidade(BigDecimal quantidade) {
        this.quantidade = quantidade;
    }

    public void setValorUnitario(BigDecimal valorUnitario) {
        this.valorUnitario = valorUnitario;
    }
}
