package dao;

import model.RespostaAluno;
import java.sql.SQLException;
import java.util.List;
import java.math.BigDecimal;

public interface RespostaAlunoDAO {
    void salvarRespostas(List<RespostaAluno> respostas) throws SQLException;
    void updateNota(long idRealizacao, long idQuestao, BigDecimal nota) throws SQLException;
    List<RespostaAluno> findByRealizacao(long idRealizacao) throws SQLException;
    BigDecimal getNotaTotal(long idRealizacao) throws SQLException;
}