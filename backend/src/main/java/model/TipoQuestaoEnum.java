package model;

public enum TipoQuestaoEnum {
    OBJETIVA("Objetiva"),
    SUBJETIVA("Subjetiva");

    private final String valor;

    TipoQuestaoEnum(String valor) {
        this.valor = valor;
    }

    @Override
    public String toString() {
        return this.valor;
    }

    public static TipoQuestaoEnum fromString(String text) {
        for (TipoQuestaoEnum b : TipoQuestaoEnum.values()) {
            if (b.valor.equalsIgnoreCase(text)) {
                return b;
            }
        }
        throw new IllegalArgumentException("Nenhum enum constante " + TipoQuestaoEnum.class.getCanonicalName() + " com o texto " + text);
    }
}