package br.com.oficina48.application.dto;

public record OrdemServicoRequest(Long veiculoId, String observacoes) {

    public OrdemServicoInput toInput() {
        return new OrdemServicoInput(veiculoId, observacoes);
    }
}
