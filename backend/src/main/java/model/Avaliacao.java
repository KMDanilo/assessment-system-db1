package model;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

public class Avaliacao {

    private Long idAvaliacao;
    private Bimestre bimestre;
    private Professor professorAplicador;
    private String titulo;
    private LocalDateTime dataHoraDisponibilizacao;
    private Integer tempoDisponivelMinutos;
    private List<AvaliacaoQuestao> questoesDaAvaliacao;

    public Avaliacao() {
    }

    public Date getDataHoraDisponibilizacaoAsDate() {
        if (this.dataHoraDisponibilizacao == null) {
            return null;
        }
        return Date.from(this.dataHoraDisponibilizacao.atZone(ZoneId.systemDefault()).toInstant());
    }

    public Long getIdAvaliacao() { return idAvaliacao; }
    public void setIdAvaliacao(Long idAvaliacao) { this.idAvaliacao = idAvaliacao; }
    public Bimestre getBimestre() { return bimestre; }
    public void setBimestre(Bimestre bimestre) { this.bimestre = bimestre; }
    public Professor getProfessorAplicador() { return professorAplicador; }
    public void setProfessorAplicador(Professor professorAplicador) { this.professorAplicador = professorAplicador; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public LocalDateTime getDataHoraDisponibilizacao() { return dataHoraDisponibilizacao; }
    public void setDataHoraDisponibilizacao(LocalDateTime dataHoraDisponibilizacao) { this.dataHoraDisponibilizacao = dataHoraDisponibilizacao; }
    public Integer getTempoDisponivelMinutos() { return tempoDisponivelMinutos; }
    public void setTempoDisponivelMinutos(Integer tempoDisponivelMinutos) { this.tempoDisponivelMinutos = tempoDisponivelMinutos; }
    public List<AvaliacaoQuestao> getQuestoesDaAvaliacao() { return questoesDaAvaliacao; }
    public void setQuestoesDaAvaliacao(List<AvaliacaoQuestao> questoesDaAvaliacao) { this.questoesDaAvaliacao = questoesDaAvaliacao; }
}