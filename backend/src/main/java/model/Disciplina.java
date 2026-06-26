package model;

public class Disciplina {

    private Long idDisciplina;
    private String nomeDisciplina;
    private String descricao;
    private Integer qtdHorasSemestrePadrao;

    public Disciplina() {
    }

    public Long getIdDisciplina() { return idDisciplina; }
    public void setIdDisciplina(Long idDisciplina) { this.idDisciplina = idDisciplina; }
    public String getNomeDisciplina() { return nomeDisciplina; }
    public void setNomeDisciplina(String nomeDisciplina) { this.nomeDisciplina = nomeDisciplina; }
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    public Integer getQtdHorasSemestrePadrao() { return qtdHorasSemestrePadrao; }
    public void setQtdHorasSemestrePadrao(Integer qtdHorasSemestrePadrao) { this.qtdHorasSemestrePadrao = qtdHorasSemestrePadrao; }
}