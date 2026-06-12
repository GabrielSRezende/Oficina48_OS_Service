package br.com.oficina48.domain.model;

import br.com.oficina48.domain.enums.Combustivel;
import br.com.oficina48.domain.enums.Cor;

public class Veiculo {

    private Long id;
    private String marca;
    private String modelo;
    private Integer ano;
    private String placa;
    private Cor cor;
    private Combustivel combustivel;
    private Integer quilometragem;
    private String renavam;
    private Cliente cliente;

    public Veiculo() {
    }

    public Veiculo(String marca, String modelo, Integer ano, String placa, Cor cor, Combustivel combustivel, Integer quilometragem, String renavam, Long clienteId) {
        this.marca = marca;
        this.modelo = modelo;
        this.ano = ano;
        this.placa = placa;
        this.cor = cor;
        this.combustivel = combustivel;
        this.quilometragem = quilometragem;
        this.renavam = renavam;
        if (clienteId != null) {
            this.cliente = new Cliente(clienteId);
        }
    }

    public Veiculo(String marca, String modelo, Integer ano, String placa, Cor cor, Combustivel combustivel, Integer quilometragem, String renavam, Cliente cliente) {
        this.marca = marca;
        this.modelo = modelo;
        this.ano = ano;
        this.placa = placa;
        this.cor = cor;
        this.combustivel = combustivel;
        this.quilometragem = quilometragem;
        this.renavam = renavam;
        this.cliente = cliente;
    }

    public Long getId() { return id; }

    public String getMarca() { return marca; }

    public Integer getAno() { return ano; }

    public String getModelo() { return modelo; }

    public String getPlaca() { return placa; }

    public Cor getCor() { return cor; }

    public Combustivel getCombustivel() { return combustivel; }

    public Integer getQuilometragem() { return quilometragem; }

    public String getRenavam() { return renavam; }

    public Cliente getCliente() { return cliente; }

    public void setId(Long id) { this.id = id; }

    public void setMarca(String marca) { this.marca = marca; }

    public void setModelo(String modelo) { this.modelo = modelo; }

    public void setPlaca(String placa) { this.placa = placa; }

    public void setAno(Integer ano) { this.ano = ano; }

    public void setCor(Cor cor) { this.cor = cor; }

    public void setCombustivel(Combustivel combustivel) { this.combustivel = combustivel; }

    public void setQuilometragem(Integer quilometragem) { this.quilometragem = quilometragem; }

    public void setRenavam(String renavam) { this.renavam = renavam; }

    public void setCliente(Cliente cliente) { this.cliente = cliente; }

    public void atualizarDados(
            String marca,
            String modelo,
            Integer ano,
            String placa,
            Cor cor,
            Combustivel combustivel,
            Integer quilometragem,
            String renavam,
            Cliente cliente
    ) {
        this.marca = marca;
        this.modelo = modelo;
        this.ano = ano;
        this.placa = placa;
        this.cor = cor;
        this.combustivel = combustivel;
        this.quilometragem = quilometragem;
        this.renavam = renavam;
        this.cliente = cliente;
    }
}
