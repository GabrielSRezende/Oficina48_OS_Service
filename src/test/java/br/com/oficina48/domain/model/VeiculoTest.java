package br.com.oficina48.domain.model;

import br.com.oficina48.domain.enums.Combustivel;
import br.com.oficina48.domain.enums.Cor;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class VeiculoTest {

    @Test
    void deveCriarVeiculoComConstrutorCompleto() {
        Cliente cliente = new Cliente(
                "Carlos",
                "12345678909",
                "11999999999"
        );

        Veiculo veiculo = new Veiculo(
                "Ford",
                "Fiesta",
                2015,
                "ABC-1234",
                Cor.PRETO,
                Combustivel.GASOLINA,
                85000,
                "12345678901",
                cliente
        );

        assertEquals("Ford", veiculo.getMarca());
        assertEquals("Fiesta", veiculo.getModelo());
        assertEquals(2015, veiculo.getAno());
        assertEquals("ABC-1234", veiculo.getPlaca());
        assertEquals(Cor.PRETO, veiculo.getCor());
        assertEquals(Combustivel.GASOLINA, veiculo.getCombustivel());
        assertEquals(85000, veiculo.getQuilometragem());
        assertEquals("12345678901", veiculo.getRenavam());
        assertEquals(cliente, veiculo.getCliente());
    }

    @Test
    void deveAtualizarTodosOsDadosDoVeiculo() {
        Veiculo veiculo = new Veiculo();

        Cliente cliente = new Cliente(
                "Ana",
                "98765432100",
                "11888888888"
        );

        veiculo.atualizarDados(
                "Chevrolet",
                "Onix",
                2020,
                "XYZ-9876",
                Cor.BRANCO,
                Combustivel.FLEX,
                40000,
                "99999999999",
                cliente
        );

        assertEquals("Chevrolet", veiculo.getMarca());
        assertEquals("Onix", veiculo.getModelo());
        assertEquals(2020, veiculo.getAno());
        assertEquals("XYZ-9876", veiculo.getPlaca());
        assertEquals(Cor.BRANCO, veiculo.getCor());
        assertEquals(Combustivel.FLEX, veiculo.getCombustivel());
        assertEquals(40000, veiculo.getQuilometragem());
        assertEquals("99999999999", veiculo.getRenavam());
        assertEquals(cliente, veiculo.getCliente());
    }

    @Test
    void devePermitirAlterarDadosViaSetters() {
        Veiculo veiculo = new Veiculo();

        veiculo.setMarca("Toyota");
        veiculo.setModelo("Corolla");
        veiculo.setAno(2022);
        veiculo.setPlaca("DEF-5555");

        assertEquals("Toyota", veiculo.getMarca());
        assertEquals("Corolla", veiculo.getModelo());
        assertEquals(2022, veiculo.getAno());
        assertEquals("DEF-5555", veiculo.getPlaca());
    }
}
