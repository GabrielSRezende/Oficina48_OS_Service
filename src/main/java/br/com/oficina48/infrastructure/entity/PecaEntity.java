package br.com.oficina48.infrastructure.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "peca", schema = "pecas")
public class PecaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String nome;
    private String codigoFabricante;
    BigDecimal preco;
    private Integer quantidadeEstoque;
    private LocalDateTime deletedAt;

    protected PecaEntity(Long id, String nome, String codigoFabricante, BigDecimal preco, int quantidadeEstoque) {
        this.id = id;
        this.nome = nome;
        this.codigoFabricante = codigoFabricante;
        this.preco = preco;
        this.quantidadeEstoque = quantidadeEstoque;
    }

    public PecaEntity(String nome, String codigoFabricante, BigDecimal preco, int quantidadeEstoque) {
        this.nome = nome;
        this.codigoFabricante = codigoFabricante;
        this.preco = preco;
        this.quantidadeEstoque = quantidadeEstoque;
    }

    public PecaEntity() {
        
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

    public LocalDateTime getDeletedAt() {
        return deletedAt;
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

    public void setDeletedAt(LocalDateTime deletedAt) {
        this.deletedAt = deletedAt;
    }

}
