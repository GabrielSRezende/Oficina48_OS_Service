package br.com.oficina48.domain.model;

import br.com.oficina48.domain.validation.DocumentoValidator;
import br.com.oficina48.infrastructure.exception.InvalidFieldException;

import br.com.oficina48.infrastructure.util.DateUtils;

import java.time.LocalDateTime;

public class Cliente {

    private Long id;
    private String nome;
    private String documento;
    private String telefone;
    private LocalDateTime dataCadastro;
    private Usuario usuario;

    public Cliente() {
    }

    public Cliente(Long id) {
        this.id = id;
    }

    public Cliente(String nome, String documento, String telefone) {
        this.nome = nome;
        setDocumento(documento);
        this.telefone = telefone;
        this.dataCadastro = LocalDateTime.now(DateUtils.DEFAULT_ZONE_ID);
    }

    public Cliente(String nome, String documento, String telefone, Long usuarioId) {
        this.nome = nome;
        setDocumento(documento);
        this.telefone = telefone;
        this.dataCadastro = LocalDateTime.now(DateUtils.DEFAULT_ZONE_ID);
        if (usuarioId != null) {
            this.usuario = new Usuario(usuarioId);
        }
    }

    public Cliente(Long id, String nome, String documento, String telefone, LocalDateTime dataCadastro) {
        this.id = id;
        this.nome = nome;
        setDocumento(documento);
        this.telefone = telefone;
        this.dataCadastro = dataCadastro;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public String getDocumento() {
        return documento;
    }

    public void setDocumento(String documento) {
        if (!DocumentoValidator.isValido(documento)) {
            throw new InvalidFieldException("Documento", documento);
        }
        this.documento = documento;
    }

    public LocalDateTime getDataCadastro() {
        return dataCadastro;
    }

    public void setDataCadastro(LocalDateTime dataCadastro) {
        this.dataCadastro = dataCadastro;
    }

}
