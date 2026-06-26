package model;


public enum StatusRealizacaoEnum {
    NAO_INICIADA("Não Iniciada"),
    EM_ANDAMENTO("Em Andamento"),
    CONCLUIDA("Concluída"),
    CORRIGIDA("Corrigida");

    private final String descricao;

    StatusRealizacaoEnum(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }

    @Override
    public String toString() {
        return this.descricao;
    }

    public static StatusRealizacaoEnum fromString(String text) {
        if (text != null) {
            for (StatusRealizacaoEnum b : StatusRealizacaoEnum.values()) {
                if (text.equalsIgnoreCase(b.descricao)) {
                    return b;
                }
            }
        }
        throw new IllegalArgumentException("Nenhum status de realização encontrado para o texto: " + text);
    }
}