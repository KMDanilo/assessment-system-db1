package dao;

import model.RealizacaoAvaliacao;
import model.StatusRealizacaoEnum;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface RealizacaoAvaliacaoDAO {

    RealizacaoAvaliacao iniciar(long idAvaliacao, long idAluno) throws SQLException;


    Optional<RealizacaoAvaliacao> read(long idRealizacao) throws SQLException;


    void finalizar(long idRealizacao, BigDecimal notaFinal, StatusRealizacaoEnum status) throws SQLException;


    void marcarComoIniciada(long idRealizacao) throws SQLException;

    List<RealizacaoAvaliacao> findByAvaliacao(long idAvaliacao) throws SQLException;
    List<RealizacaoAvaliacao> findDisponiveisByAluno(long idAluno) throws SQLException;
}