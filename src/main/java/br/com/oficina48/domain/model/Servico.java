package br.com.oficina48.domain.model;

import java.math.BigDecimal;
import java.util.Optional;

public class Servico {

    private Long id;
    private String nome;
    private String descricao;
    private BigDecimal precoBase;

    public Servico() {}

    public Servico(Long id, String nome, String descricao, BigDecimal precoBase) {
        this.id = id;
        this.nome = nome;
        this.descricao = descricao;
        this.precoBase = precoBase;
    }

    public Servico(String nome, String descricao, BigDecimal precoBase) {
        this.nome = nome;
        this.descricao = descricao;
        this.precoBase = precoBase;
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getDescricao() {
        return descricao;
    }

    public BigDecimal getPrecoBase() {
        return precoBase;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public void setPrecoBase(BigDecimal precoBase) {
        this.precoBase = precoBase;
    }

    public void atualizarDados(String nome, String descricao, BigDecimal precoBase) {
        Optional.ofNullable(nome).ifPresent(this::setNome);
        Optional.ofNullable(descricao).ifPresent(this::setDescricao);
        Optional.ofNullable(precoBase).ifPresent(this::setPrecoBase);
    }


}
