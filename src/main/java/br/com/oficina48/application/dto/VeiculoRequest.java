package br.com.oficina48.application.dto;

import br.com.oficina48.domain.enums.Combustivel;
import br.com.oficina48.domain.enums.Cor;
import br.com.oficina48.domain.model.Veiculo;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record VeiculoRequest (
        @NotBlank(message = "Marca não pode ser branco ou null")
        String marca,
        @NotBlank(message = "Modelo não pode ser branco ou null")
        String modelo,
        @NotNull(message = "Ano não pode ser null")
        @Min(value = 1886, message = "Ano deve ser válido")
        Integer ano,
        @NotBlank(message = "Placa não pode ser branco ou null")
        String placa,
        @NotNull(message = "Cor não pode ser null")
        Cor cor,
        @NotNull(message = "Combustível não pode ser null")
        Combustivel combustivel,
        @NotNull(message = "Quilometragem não pode ser null")
        @PositiveOrZero(message = "Quilometragem deve ser maior ou igual a zero")
        Integer quilometragem,
        @NotBlank(message = "Renavam não pode ser branco ou null")
        String renavam,
        @NotNull(message = "Cliente não pode ser null")
        Long clienteId)
    {
        public Veiculo createModel() {
            return new Veiculo(marca, modelo, ano, placa, cor, combustivel, quilometragem, renavam, clienteId);
        }

        @Override
        public String marca() { return marca; }

        @Override
        public String modelo() { return modelo; }

        @Override
        public Integer ano() { return ano; }

        @Override
        public String placa() { return placa; }

        @Override
        public Cor cor() { return cor; }

        @Override
        public Combustivel combustivel() { return combustivel; }

        @Override
        public Integer quilometragem() { return quilometragem; }

        @Override
        public String renavam() { return renavam; }

        @Override
        public Long clienteId() { return clienteId; }

}
