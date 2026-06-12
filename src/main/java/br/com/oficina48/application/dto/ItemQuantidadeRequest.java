package br.com.oficina48.application.dto;

public record ItemQuantidadeRequest(
        Long id,
        Double quantidade
) {
    public ItemQuantidadeInput toInput() {
        return new ItemQuantidadeInput(this.id,
                this.quantidade
        );
    }
}
