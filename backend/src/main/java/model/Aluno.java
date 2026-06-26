package model;

public class Aluno extends Usuario {

    private String matricula;

    public Aluno() {
        super();
    }

    public String getMatricula() { return matricula; }
    public void setMatricula(String matricula) { this.matricula = matricula; }
}