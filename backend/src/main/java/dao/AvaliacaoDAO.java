package dao;

import model.Avaliacao;
import model.RelatorioDistribuicaoNotas;
import model.RelatorioMediaAvaliacao;
import java.sql.SQLException;
import java.util.List;

public interface AvaliacaoDAO extends DAO<Avaliacao> {
    List<Avaliacao> findAvaliacoesDisponiveis(long idAluno) throws SQLException;
    List<Avaliacao> findByProfessor(long idProfessor) throws SQLException;
    List<RelatorioMediaAvaliacao> getMediasPorAvaliacao(long idTurma) throws SQLException;
    List<RelatorioDistribuicaoNotas> getDistribuicaoNotas(long idTurma) throws SQLException;
    List<RelatorioMediaAvaliacao> getNotasPorAvaliacaoAluno(long idAluno) throws SQLException;
}