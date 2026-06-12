package br.com.oficina48.infrastructure.exception;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDateTime;

public record ErrorResponse(
        LocalDateTime timestamp,
        int status,
        @JsonProperty("erro")
        String error,
        @JsonProperty("mensagem")
        String message
) {
}
