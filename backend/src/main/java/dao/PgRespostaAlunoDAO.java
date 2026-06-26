package dao;

import model.OpcaoQuestao;
import model.Questao;
import model.RealizacaoAvaliacao;
import model.RespostaAluno;
import java.math.BigDecimal;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class PgRespostaAlunoDAO implements RespostaAlunoDAO {

    private final Connection connection;
    private static final String SALVAR_RESPOSTA_QUERY = "INSERT INTO resposta_aluno(id_realizacao, id_questao, id_opcao_escolhida, texto_resposta, nota_atribuida_questao) VALUES (?, ?, ?, ?, ?);";
    private static final String FIND_BY_REALIZACAO_QUERY = "select * from resposta_aluno where id_realizacao = ?;";
    private static final String UPDATE_NOTA_QUERY = "update resposta_aluno set nota_atribuida_questao = ? where id_realizacao = ? and id_questao = ?;";
    private static final String GET_NOTA_TOTAL_QUERY = "SELECT COALESCE(SUM(nota_atribuida_questao), 0) AS nota_total FROM resposta_aluno WHERE id_realizacao = ?;";

    public PgRespostaAlunoDAO(Connection connection) {
        this.connection = connection;
    }

    @Override
    public void salvarRespostas(List<RespostaAluno> respostas) throws SQLException {
        try {
            connection.setAutoCommit(false);
            try (PreparedStatement ps = connection.prepareStatement(SALVAR_RESPOSTA_QUERY)) {
                for (RespostaAluno resposta : respostas) {
                    ps.setLong(1, resposta.getRealizacao().getIdRealizacao());
                    ps.setLong(2, resposta.getQuestao().getIdQuestao());

                    if (resposta.getOpcaoEscolhida() != null) {
                        ps.setLong(3, resposta.getOpcaoEscolhida().getIdOpcao());
                    } else {
                        ps.setNull(3, Types.BIGINT);
                    }

                    ps.setString(4, resposta.getTextoResposta());

                    if (resposta.getNotaAtribuidaQuestao() != null) {
                        ps.setBigDecimal(5, resposta.getNotaAtribuidaQuestao());
                    } else {
                        ps.setNull(5, Types.NUMERIC);
                    }

                    ps.addBatch();
                }
                ps.executeBatch();
            }
            connection.commit();
        } catch (SQLException e) {
            connection.rollback();
            Logger.getLogger(PgRespostaAlunoDAO.class.getName()).log(Level.SEVERE, "DAO", e);
            throw new SQLException("Erro ao salvar respostas do aluno.", e);
        } finally {
            connection.setAutoCommit(true);
        }
    }

    @Override
    public List<RespostaAluno> findByRealizacao(long idRealizacao) throws SQLException {
        List<RespostaAluno> respostas = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(FIND_BY_REALIZACAO_QUERY)) {
            ps.setLong(1, idRealizacao);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    RespostaAluno resposta = new RespostaAluno();

                    RealizacaoAvaliacao realizacao = new RealizacaoAvaliacao();
                    realizacao.setIdRealizacao(rs.getLong("id_realizacao"));
                    resposta.setRealizacao(realizacao);

                    Questao questao = new Questao();
                    questao.setIdQuestao(rs.getLong("id_questao"));
                    resposta.setQuestao(questao);


                    long idOpcao = rs.getLong("id_opcao_escolhida");
                    if (!rs.wasNull()) {
                        OpcaoQuestao opcao = new OpcaoQuestao();
                        opcao.setIdOpcao(idOpcao);
                        resposta.setOpcaoEscolhida(opcao);
                    }

                    resposta.setTextoResposta(rs.getString("texto_resposta"));
                    resposta.setNotaAtribuidaQuestao(rs.getBigDecimal("nota_atribuida_questao"));

                    respostas.add(resposta);
                }
            }
        } catch (SQLException ex) {
            Logger.getLogger(PgRespostaAlunoDAO.class.getName()).log(Level.SEVERE, "DAO", ex);
            throw new SQLException("Erro ao buscar respostas do aluno.", ex);
        }
        return respostas;
    }

    @Override
    public void updateNota(long idRealizacao, long idQuestao, BigDecimal nota) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement(UPDATE_NOTA_QUERY)) {
            ps.setBigDecimal(1, nota);
            ps.setLong(2, idRealizacao);
            ps.setLong(3, idQuestao);
            ps.executeUpdate();
        } catch (SQLException ex) {
            Logger.getLogger(PgRespostaAlunoDAO.class.getName()).log(Level.SEVERE, "DAO", ex);
            throw new SQLException("Erro ao atualizar a nota da questão.", ex);
        }
    }

    @Override
    public BigDecimal getNotaTotal(long idRealizacao) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement(GET_NOTA_TOTAL_QUERY)) {
            ps.setLong(1, idRealizacao);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getBigDecimal("nota_total");
                }
            }
        } catch (SQLException ex) {
            Logger.getLogger(PgRespostaAlunoDAO.class.getName()).log(Level.SEVERE, "DAO", ex);
            throw new SQLException("Erro ao calcular a nota total da realização.", ex);
        }
        return BigDecimal.ZERO;
    }
}