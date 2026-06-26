package model;

import java.math.BigDecimal;

public class AvaliacaoQuestao {

    private Avaliacao avaliacao;
    private Questao questao;
    private BigDecimal valorQuestao;

    public AvaliacaoQuestao() {
    }

    public Avaliacao getAvaliacao() { return avaliacao; }
    public void setAvaliacao(Avaliacao avaliacao) { this.avaliacao = avaliacao; }
    public Questao getQuestao() { return questao; }
    public void setQuestao(Questao questao) { this.questao = questao; }
    public BigDecimal getValorQuestao() { return valorQuestao; }
    public void setValorQuestao(BigDecimal valorQuestao) { this.valorQuestao = valorQuestao; }
}