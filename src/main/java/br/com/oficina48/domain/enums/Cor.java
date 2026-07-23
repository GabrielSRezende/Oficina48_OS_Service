package br.com.oficina48.domain.enums;

public enum Cor {
    BRANCO("Branco"),
    PRETO("Preto"),
    PRATA("Prata"),
    CINZA("Cinza"),
    VERMELHO("Vermelho"),
    AZUL("Azul"),
    VERDE("Verde"),
    AMARELO("Amarelo"),
    BEGE("Bege"),
    MARROM("Marrom"),
    LARANJA("Laranja"),
    ROSA("Rosa"),
    OUTROS("Outros");

    private final String descricao;

    Cor(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
