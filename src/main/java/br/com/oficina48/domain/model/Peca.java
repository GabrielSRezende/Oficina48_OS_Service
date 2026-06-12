package br.com.oficina48.domain.model;

import br.com.oficina48.infrastructure.exception.BusinessException;

import java.math.BigDecimal;
import java.util.Optional;

public class Peca {
    private Long id;
    private String nome;
    private String codigoFabricante;
    private BigDecimal preco;
    private Integer quantidadeEstoque;

    public Peca() {

    }
    
    public Peca(String nome, String codigoFabricante, BigDecimal preco, Integer quantidadeEstoque) {
        this.nome = nome;
        this.codigoFabricante = codigoFabricante;
        this.preco = preco;
        this.quantidadeEstoque = quantidadeEstoque;
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getCodigoFabricante() {
        return codigoFabricante;
    }

    public BigDecimal getPreco() {
        return preco;
    }

    public int getQuantidadeEstoque() {
        return quantidadeEstoque;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public void setCodigoFabricante(String codigoFabricante) {
        this.codigoFabricante = codigoFabricante;
    }

    public void setPreco(BigDecimal preco) {
        this.preco = preco;
    }

    public void setQuantidadeEstoque(Integer quantidadeEstoque) {
        this.quantidadeEstoque = quantidadeEstoque;
    }

    public void atualizarDados(String nome, String codigoFabricante, BigDecimal preco, int quantidadeEstoque) {
        Optional.ofNullable(nome).ifPresent(this::setNome);
        Optional.ofNullable(codigoFabricante).ifPresent(this::setCodigoFabricante);
        Optional.ofNullable(preco).ifPresent(this::setPreco);
        Optional.ofNullable(quantidadeEstoque).ifPresent(this::setQuantidadeEstoque);
    }

    public void baixarEstoque(int quantidade) {
        if (quantidade <= 0) {
            throw new BusinessException("Quantidade inválida para peça");
        }

        if (this.quantidadeEstoque < quantidade) {
            throw new BusinessException(
                    "Estoque insuficiente para a peça: " + this.nome
            );
        }

        this.quantidadeEstoque -= quantidade;
    }
}