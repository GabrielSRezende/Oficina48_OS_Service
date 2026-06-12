package br.com.oficina48;

import br.com.oficina48.domain.enums.Combustivel;
import br.com.oficina48.domain.enums.Cor;
import br.com.oficina48.domain.model.Cliente;
import br.com.oficina48.domain.model.Veiculo;

public class MockVeiculoFactory {

    public Veiculo mockVeiculo(Cliente cliente) {
        return new Veiculo("Marca 01", "Modelo 02", 2026, "PLA0C45", Cor.BRANCO, Combustivel.GASOLINA, 10000, "00123456791", cliente);
    }

}
