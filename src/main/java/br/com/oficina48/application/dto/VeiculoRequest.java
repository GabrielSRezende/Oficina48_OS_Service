package br.com.oficina48.application.dto;

import br.com.oficina48.domain.enums.Combustivel;
import br.com.oficina48.domain.enums.Cor;
import br.com.oficina48.domain.model.Veiculo;

public record VeiculoRequest (String marca, String modelo, Integer ano, String placa, Cor cor, Combustivel combustivel, Integer quilometragem, String renavam, Long clienteId)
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
