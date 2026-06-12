package br.com.oficina48.domain.model;

import br.com.oficina48.infrastructure.exception.BusinessException;

import java.math.BigDecimal;
import java.util.Optional;

public class Insumo {
    private Long id;
    public String nome;
    public String unidade;
    public BigDecimal precoUnitario;
    public BigDecimal quantidadeEstoque;

    public Insumo() {

    }
    
    public Insumo(String nome, String unidade, BigDecimal precoUnitario, BigDecimal quantidadeEstoque) {
        this.nome = nome;
        this.unidade = unidade;
        this.precoUnitario = precoUnitario;
        this.quantidadeEstoque = quantidadeEstoque;
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getUnidade() {
        return unidade;
    }

    public BigDecimal getPrecoUnitario() {
        return precoUnitario;
    }

    public BigDecimal getQuantidadeEstoque() {
        return quantidadeEstoque;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public void setUnidade(String unidade) {
        this.unidade = unidade;
    }

    public void setPrecoUnitario(BigDecimal precoUnitario) {
        this.precoUnitario = precoUnitario;
    }

    public void setQuantidadeEstoque(BigDecimal quantidadeEstoque) {
        this.quantidadeEstoque = quantidadeEstoque;
    }

    public void atualizarDados(String nome, String unidade, BigDecimal precoUnitario, BigDecimal quantidadeEstoque) {
        Optional.ofNullable(nome).ifPresent(this::setNome);
        Optional.ofNullable(unidade).ifPresent(this::setUnidade);
        Optional.ofNullable(precoUnitario).ifPresent(this::setPrecoUnitario);
        Optional.ofNullable(quantidadeEstoque).ifPresent(this::setQuantidadeEstoque);
    }

    public void baixarEstoque(BigDecimal quantidade) {
        if (quantidade == null || quantidade.signum() <= 0) {
            throw new BusinessException("Quantidade inválida para insumo");
        }

        if (this.quantidadeEstoque.compareTo(quantidade) < 0) {
            throw new BusinessException(
                    "Estoque insuficiente para o insumo: " + this.nome
            );
        }

        this.quantidadeEstoque = this.quantidadeEstoque.subtract(quantidade);
    }
}