package br.com.oficina48.application.dto;

import br.com.oficina48.domain.enums.Combustivel;
import br.com.oficina48.domain.enums.Cor;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class VeiculoResponseTest {

    @Test
    void devePreencherVeiculoResponse() {
        VeiculoResponse response = new VeiculoResponse(1L, "Fiat","Uno",2020,"ABC-1234",Cor.BRANCO,Combustivel.FLEX,45000,"987654321", 5L);

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.marca()).isEqualTo("Fiat");
        assertThat(response.modelo()).isEqualTo("Uno");
        assertThat(response.ano()).isEqualTo(2020);
        assertThat(response.placa()).isEqualTo("ABC-1234");
        assertThat(response.cor()).isEqualTo(Cor.BRANCO);
        assertThat(response.combustivel()).isEqualTo(Combustivel.FLEX);
        assertThat(response.quilometragem()).isEqualTo(45000);
        assertThat(response.renavam()).isEqualTo("987654321");
        assertThat(response.clienteId()).isEqualTo(5L);
    }
}

