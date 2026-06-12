package br.com.oficina48.infrastructure.entity;

import br.com.oficina48.domain.enums.Combustivel;
import br.com.oficina48.domain.enums.Cor;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "veiculo", schema = "dados_veiculo")
public class VeiculoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String marca;
    private String modelo;
    private Integer ano;
    private String placa;
    private Cor cor;
    private Combustivel combustivel;
    private Integer quilometragem;
    private String renavam;
    private LocalDateTime deletedAt;

    @ManyToOne
    @JoinColumn(name = "cliente_id", nullable = false)
    private ClienteEntity cliente;

    public Long getId() { return id; }

    public String getMarca() { return marca; }

    public Integer getAno() { return ano; }

    public String getModelo() { return modelo; }

    public String getPlaca() { return placa; }

    public Cor getCor() { return cor; }

    public Combustivel getCombustivel() { return combustivel; }

    public Integer getQuilometragem() { return quilometragem; }

    public String getRenavam() { return renavam; }

    public ClienteEntity getCliente() { return cliente; }

    public LocalDateTime getDeletedAt() { return deletedAt; }

    public void setId(Long id) { this.id = id; }

    public void setMarca(String marca) { this.marca = marca; }

    public void setModelo(String modelo) { this.modelo = modelo; }

    public void setPlaca(String placa) { this.placa = placa; }

    public void setAno(Integer ano) { this.ano = ano; }

    public void setCor(Cor cor) { this.cor = cor; }

    public void setCombustivel(Combustivel combustivel) { this.combustivel = combustivel; }

    public void setQuilometragem(Integer quilometragem) { this.quilometragem = quilometragem; }

    public void setRenavam(String renavam) { this.renavam = renavam; }

    public void setCliente(ClienteEntity cliente) { this.cliente = cliente; }

    public void setDeletedAt(LocalDateTime deletedAt) { this.deletedAt = deletedAt; }    
}
