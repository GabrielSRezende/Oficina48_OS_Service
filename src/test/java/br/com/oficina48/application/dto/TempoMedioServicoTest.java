package br.com.oficina48.application.dto;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class TempoMedioServicoTest {

    @Test
    void deveCriarTempoMedioServico() {
        TempoMedioServico tempo =
                new TempoMedioServico(1L, "Troca de óleo", 1800.0);

        assertThat(tempo.servicoId()).isEqualTo(1L);
        assertThat(tempo.nomeServico()).isEqualTo("Troca de óleo");
        assertThat(tempo.tempoMedioSegundos()).isEqualTo(1800.0);
    }
}
