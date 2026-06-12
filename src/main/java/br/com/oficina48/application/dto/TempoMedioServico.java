package br.com.oficina48.application.dto;

public record TempoMedioServico(
        Long servicoId,
        String nomeServico,
        Double tempoMedioSegundos
) {}

