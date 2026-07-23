package br.com.oficina48.infrastructure.entity;

import java.time.LocalDateTime;

import jakarta.persistence.*;

@Entity
@Table(name = "perfil")
public class PerfilEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nome;
    private LocalDateTime deletedAt;

    public PerfilEntity() {
        // Construtor sem argumentos exigido pelo JPA
    }

    public PerfilEntity(Long id, String nome) {
        this.id = id;
        this.nome = nome;
    }

    public Long getId() { 
        return id; 
    }

    public String getNome() { 
        return nome; 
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

    public void setDeletedAt(LocalDateTime deletedAt) {
        this.deletedAt = deletedAt;
    }
}
