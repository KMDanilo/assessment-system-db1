package dao;

import model.RelatorioEvolucaoBimestral;
import model.Turma;
import java.sql.SQLException;
import java.util.List;

public interface TurmaDAO extends DAO<Turma> {
    List<Turma> findByProfessor(long idProfessor) throws SQLException;
    List<RelatorioEvolucaoBimestral> getEvolucaoNotasBimestre(long idTurma) throws SQLException;
    List<RelatorioEvolucaoBimestral> getMediaPorBimestreAluno(long idAluno) throws SQLException;
}