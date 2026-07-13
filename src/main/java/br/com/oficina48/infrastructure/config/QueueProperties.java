package br.com.oficina48.infrastructure.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "queue")
public record QueueProperties(
        String diagnosticoSolicitado,
        String execucaoSolicitada,
        String falhaExecutionService,
        String orcamentoReprovado,
        String faturamentoConcluido,
        String execucaoFinalizada,
        String diagnosticoFinalizado,
        String orcamentoAprovado,
        String orcamentoSolicitado,
        String faturamentoSolicitado,
        String orcamentoReprovadoExecution
) {
}
