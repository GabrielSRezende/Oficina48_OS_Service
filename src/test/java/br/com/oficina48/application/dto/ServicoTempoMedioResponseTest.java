package br.com.oficina48.application.dto;

import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;

class ServicoTempoMedioResponseTest {

    @Test
    void deveCriarTempoMedioResponse() {
        Duration duration = Duration.ofMinutes(30);

        ServicoTempoMedioResponse response =
                new ServicoTempoMedioResponse(1L, "Troca de óleo", duration);

        assertThat(response.servicoId()).isEqualTo(1L);
        assertThat(response.nomeServico()).isEqualTo("Troca de óleo");
        assertThat(response.tempoMedioExecucao()).isEqualTo(duration);
    }
}

