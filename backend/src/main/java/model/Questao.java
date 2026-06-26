package model;

import java.util.List;

public class Questao {

    private Long idQuestao;
    private String enunciado;
    private TipoQuestaoEnum tipoQuestao;
    private Professor professorCriador;
    private String gabaritoDescritivo;
    private List<OpcaoQuestao> opcoes;

    public Questao() {
    }

    public Long getIdQuestao() { return idQuestao; }
    public void setIdQuestao(Long idQuestao) { this.idQuestao = idQuestao; }
    public String getEnunciado() { return enunciado; }
    public void setEnunciado(String enunciado) { this.enunciado = enunciado; }
    public TipoQuestaoEnum getTipoQuestao() { return tipoQuestao; }
    public void setTipoQuestao(TipoQuestaoEnum tipoQuestao) { this.tipoQuestao = tipoQuestao; }
    public Professor getProfessorCriador() { return professorCriador; }
    public void setProfessorCriador(Professor professorCriador) { this.professorCriador = professorCriador; }
    public String getGabaritoDescritivo() { return gabaritoDescritivo; }
    public void setGabaritoDescritivo(String gabaritoDescritivo) { this.gabaritoDescritivo = gabaritoDescritivo; }
    public List<OpcaoQuestao> getOpcoes() { return opcoes; }
    public void setOpcoes(List<OpcaoQuestao> opcoes) { this.opcoes = opcoes; }
}