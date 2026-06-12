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

    private final String cor;

    Cor(String cor) {
        this.cor = cor;
    }

    public String getDescricao() {
        return cor;
    }
}
