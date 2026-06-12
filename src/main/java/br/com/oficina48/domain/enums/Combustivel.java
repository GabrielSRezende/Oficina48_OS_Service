package br.com.oficina48.domain.enums;

public enum Combustivel {
    GASOLINA("Gasolina"),
    ETANOL("Etanol"),
    FLEX("Flex"),
    DIESEL("Diesel"),
    HIBRIDO("Híbrido"),
    ELETRICO("Elétrico"),
    GNV("Gás Natural Veícular"),
    OUTROS("Outros");

    private final String combustivel;

    Combustivel(String combustivel) {
        this.combustivel = combustivel;
    }

    public String getDescricao() {
        return combustivel;
    }
}
