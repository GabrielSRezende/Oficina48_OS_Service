package br.com.oficina48.domain.model;

import java.math.BigDecimal;

public class ItemPeca {

    private Long id;
    private Peca peca;
    private int quantidade;
    private BigDecimal valorUnitario;

    public ItemPeca(Peca peca, int quantidade, BigDecimal valorUnitario) {
        this.peca = peca;
        this.quantidade = quantidade;
        this.valorUnitario = valorUnitario;
    }

    public BigDecimal calcularTotal() {
        return valorUnitario.multiply(BigDecimal.valueOf(quantidade));
    }

    public Peca getPeca() {
        return peca;
    }

    public int getQuantidade() {
        return quantidade;
    }

    public BigDecimal getValorUnitario() {
        return valorUnitario;
    }

    public void setPeca(Peca peca) {
        this.peca = peca;
    }

    public void setQuantidade(int quantidade) {
        this.quantidade = quantidade;
    }

    public void setValorUnitario(BigDecimal valorUnitario) {
        this.valorUnitario = valorUnitario;
    }
}
