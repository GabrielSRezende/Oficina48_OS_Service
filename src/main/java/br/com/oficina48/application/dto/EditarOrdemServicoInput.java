package br.com.oficina48.application.dto;

import java.math.BigDecimal;
import java.util.List;

public record EditarOrdemServicoInput (
        Long veiculoId,
        String observacoes,
        List<ItemInput> servicos,
        List<ItemInput> pecas,
        List<ItemInput> insumos
) {

public record ItemInput(
        Long id,
        BigDecimal quantidade
) {}
}
