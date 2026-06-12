package br.com.oficina48.domain.model;

public class Perfil {

    private Long id;
    private String nome;

    public Perfil(Long id, String nome) {
        this.id = id;
        this.nome = nome;
    }

    public Perfil(String nome) {
        this.nome = nome;
    }

    public Long getId() { return id; }
    public String getNome() { return nome; }

    public void alterarNome(String nome) {
        this.nome = nome;
    }
}

