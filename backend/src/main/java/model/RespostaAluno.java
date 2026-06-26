package model;

import java.math.BigDecimal;

public class RespostaAluno {

    private RealizacaoAvaliacao realizacao;
    private Questao questao;
    private OpcaoQuestao opcaoEscolhida;
    private String textoResposta;
    private BigDecimal notaAtribuidaQuestao;

    public RespostaAluno() {
    }

    public RealizacaoAvaliacao getRealizacao() { return realizacao; }
    public void setRealizacao(RealizacaoAvaliacao realizacao) { this.realizacao = realizacao; }
    public Questao getQuestao() { return questao; }
    public void setQuestao(Questao questao) { this.questao = questao; }
    public OpcaoQuestao getOpcaoEscolhida() { return opcaoEscolhida; }
    public void setOpcaoEscolhida(OpcaoQuestao opcaoEscolhida) { this.opcaoEscolhida = opcaoEscolhida; }
    public String getTextoResposta() { return textoResposta; }
    public void setTextoResposta(String textoResposta) { this.textoResposta = textoResposta; }
    public BigDecimal getNotaAtribuidaQuestao() { return notaAtribuidaQuestao; }
    public void setNotaAtribuidaQuestao(BigDecimal notaAtribuidaQuestao) { this.notaAtribuidaQuestao = notaAtribuidaQuestao; }
}