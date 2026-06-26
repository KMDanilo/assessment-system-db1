package dao;

import model.Questao;
import java.util.List;
import java.sql.SQLException;

public interface QuestaoDAO extends DAO<Questao> {
    List<Questao> findByAvaliacaoId(long idAvaliacao) throws SQLException;

    List<Questao> findByProfessor(long idProfessor) throws SQLException;
}