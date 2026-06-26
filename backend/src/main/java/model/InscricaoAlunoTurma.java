package model;

import java.time.LocalDate;

public class InscricaoAlunoTurma {

    private Aluno aluno;
    private Turma turma;
    private LocalDate dataInscricao;

    public InscricaoAlunoTurma() {
    }

    public Aluno getAluno() { return aluno; }
    public void setAluno(Aluno aluno) { this.aluno = aluno; }
    public Turma getTurma() { return turma; }
    public void setTurma(Turma turma) { this.turma = turma; }
    public LocalDate getDataInscricao() { return dataInscricao; }
    public void setDataInscricao(LocalDate dataInscricao) { this.dataInscricao = dataInscricao; }
}