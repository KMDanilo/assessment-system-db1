package dao;

import model.Aluno;
import model.Turma; // IMPORT ADICIONADO
import java.sql.SQLException;
import java.util.List;

public interface InscricaoAlunoTurmaDAO {
    void inscrever(long idAluno, long idTurma) throws SQLException;
    void desinscrever(long idAluno, long idTurma) throws SQLException;
    List<Aluno> getAlunosByTurma(long idTurma) throws SQLException;
    List<Aluno> getAlunosNaoInscritos(long idTurma) throws SQLException;

    List<Turma> findTurmasByAluno(long idAluno) throws SQLException;
}