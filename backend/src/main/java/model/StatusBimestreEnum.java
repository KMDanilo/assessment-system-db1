package model;

public enum StatusBimestreEnum {
    ABERTO("Aberto"),
    FECHADO("Fechado");

    private final String descricao;

    StatusBimestreEnum(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}