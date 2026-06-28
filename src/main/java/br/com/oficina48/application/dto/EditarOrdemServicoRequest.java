package br.com.oficina48.application.dto;

public record EditarOrdemServicoRequest(Long veiculoId, String observacoes) {

    public EditarOrdemServicoInput toInput() {
        return new EditarOrdemServicoInput(veiculoId, observacoes);
    }
}
