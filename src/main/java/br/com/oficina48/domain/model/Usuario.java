package br.com.oficina48.domain.model;

import br.com.oficina48.infrastructure.util.DateUtils;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

public class Usuario {

    private Long id;
    private String nome;
    private String email;
    private String senha;
    private boolean ativo = true;
    private Set<Perfil> perfis = new HashSet<>();
    private LocalDateTime criadoEm;

    public Usuario() {
    }
    public Usuario(Long id) {
        this.id = id;
    }

    public Usuario(String nome, String email, String senha,
                   Set<Perfil> perfis) {

        this.nome = nome;
        this.email = email;
        this.senha = senha;
        this.perfis = perfis != null ? perfis : new HashSet<>();
    }

    public Usuario(Long id, String nome, String email, String senha, boolean ativo,
                   Set<Perfil> perfis) {

        this.id = id;
        this.nome = nome;
        this.email = email;
        this.senha = senha;
        this.ativo = ativo;
        this.perfis = perfis != null ? perfis : new HashSet<>();
    }

    public Usuario(Long id, String nome, String email, String senha, boolean ativo,
                   Set<Perfil> perfis, LocalDateTime criadoEm) {

        this.id = id;
        this.nome = nome;
        this.email = email;
        this.senha = senha;
        this.ativo = ativo;
        this.perfis = perfis != null ? perfis : new HashSet<>();
        this.criadoEm = criadoEm;
    }

    public Usuario(String nome, String email, String senha) {
        this.nome = nome;
        this.email = email;
        this.senha = senha;
        this.criadoEm = LocalDateTime.now(DateUtils.DEFAULT_ZONE_ID);
        this.ativo = true;
    }

    // ------------------------------------
    // GETTERS
    // ------------------------------------

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getEmail() {
        return email;
    }

    public String getSenha() {
        return senha;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public Set<Perfil> getPerfis() {
        return perfis;
    }

    public LocalDateTime getCriadoEm() {
        return criadoEm;
    }

    // ------------------------------------
    // SETTERS
    // ------------------------------------

    public void setId(Long id) {
        this.id = id;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setSenha(String senha) {
        this.senha = senha;
    }

    public void setAtivo(boolean ativo) {
        this.ativo = ativo;
    }

    public void setPerfis(Set<Perfil> perfis) {
        this.perfis = perfis;
    }

    public void setCriadoEm(LocalDateTime criadoEm) {
        this.criadoEm = criadoEm;
    }

    // ------------------------------------
    // REGRAS DE NEGÓCIO
    // ------------------------------------
    public void adicionarPerfil(Perfil perfil) {
        this.perfis.add(perfil);
    }

    public void removerPerfil(Perfil perfil) {
        this.perfis.remove(perfil);
    }

    public void atualizarDados(String nome, String email) {
        Optional.ofNullable(nome).ifPresent(this::setNome);
        Optional.ofNullable(email).ifPresent(this::setEmail);
    }
}
