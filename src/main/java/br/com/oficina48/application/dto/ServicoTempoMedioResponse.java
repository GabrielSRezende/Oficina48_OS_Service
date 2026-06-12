package br.com.oficina48.application.dto;

import java.time.Duration;

public record ServicoTempoMedioResponse(
        Long servicoId,
        String nomeServico,
        Duration tempoMedioExecucao
) {
}
