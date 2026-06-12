package br.com.oficina48.domain.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class ItemServico {

    private Long id;
    private Servico servico;
    private int quantidade;
    private BigDecimal valor;

    private LocalDateTime inicioExecucao;
    private LocalDateTime fimExecucao;

    public ItemServico(Servico servico, int quantidade, BigDecimal valor) {
        this.servico = servico;
        this.quantidade = quantidade;
        this.valor = valor;
    }

    public BigDecimal calcularTotal() {
        return valor.multiply(BigDecimal.valueOf(quantidade));
    }

    public Servico getServico() {
        return servico;
    }

    public int getQuantidade() {
        return quantidade;
    }

    public BigDecimal getValorUnitario() {
        return valor;
    }

    public void setServico(Servico servico) {
        this.servico = servico;
    }

    public void setQuantidade(int quantidade) {
        this.quantidade = quantidade;
    }

    public void setValorUnitario(BigDecimal valor) {
        this.valor = valor;
    }

    public void iniciarExecucao() {
        this.inicioExecucao = LocalDateTime.now();
    }

    public void finalizarExecucao() {
        this.fimExecucao = LocalDateTime.now();
    }
}
