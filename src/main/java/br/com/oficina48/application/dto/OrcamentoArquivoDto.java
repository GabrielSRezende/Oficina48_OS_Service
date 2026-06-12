package br.com.oficina48.application.dto;

import java.math.BigDecimal;
import java.util.List;

public record OrcamentoArquivoDto(
        Long ordemServicoId,
        String nomeCliente,
        List<ItemOrcamentoDto> servicos,
        List<ItemOrcamentoDto> pecas,
        List<ItemOrcamentoDto> insumos,
        BigDecimal valorTotal
) {
}
