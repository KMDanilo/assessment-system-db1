package dao;

import model.*;
import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

public class PgRealizacaoAvaliacaoDAO implements RealizacaoAvaliacaoDAO {

    private final Connection connection;

    public PgRealizacaoAvaliacaoDAO(Connection connection) {
        this.connection = connection;
    }

    private static final String FIND_BY_AVALIACAO_QUERY = "SELECT ra.*, a.titulo, a.tempo_disponivel_minutos, u.id_usuario, u.nome " +
            "FROM realizacao_avaliacao ra " +
            "JOIN avaliacao a ON ra.id_avaliacao = a.id_avaliacao " +
            "JOIN usuario u ON ra.id_aluno = u.id_usuario " +
            "WHERE ra.id_avaliacao = ? ORDER BY u.nome;";




    @Override
    public RealizacaoAvaliacao iniciar(long idAvaliacao, long idAluno) throws SQLException {
        String sql = "INSERT INTO realizacao_avaliacao(id_avaliacao, id_aluno, status_realizacao) VALUES (?, ?, 'Não Iniciada');";
        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, idAvaliacao);
            ps.setLong(2, idAluno);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    RealizacaoAvaliacao realizacao = new RealizacaoAvaliacao();
                    realizacao.setIdRealizacao(rs.getLong(1));
                    return realizacao;
                } else {
                    throw new SQLException("Falha ao criar registro de realização.");
                }
            }
        } catch (SQLException ex) {
            Logger.getLogger(PgRealizacaoAvaliacaoDAO.class.getName()).log(Level.SEVERE, "DAO", ex);
            throw new SQLException("Erro ao criar realização de avaliação.", ex);
        }
    }


    @Override
    public void marcarComoIniciada(long idRealizacao) throws SQLException {
        String sql = "UPDATE realizacao_avaliacao SET data_hora_inicio = CURRENT_TIMESTAMP, status_realizacao = 'Em Andamento' WHERE id_realizacao = ?;";
        try(PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, idRealizacao);
            ps.executeUpdate();
        } catch (SQLException ex) {
            Logger.getLogger(PgRealizacaoAvaliacaoDAO.class.getName()).log(Level.SEVERE, "DAO", ex);
            throw new SQLException("Erro ao marcar avaliação como iniciada.", ex);
        }
    }

    @Override
    public void finalizar(long idRealizacao, BigDecimal notaFinal, StatusRealizacaoEnum status) throws SQLException {
        String sql = "UPDATE realizacao_avaliacao SET data_hora_fim = CURRENT_TIMESTAMP, nota_obtida_total = ?, status_realizacao = ? WHERE id_realizacao = ?;";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            if(notaFinal != null) {
                ps.setBigDecimal(1, notaFinal);
            } else {
                ps.setNull(1, Types.NUMERIC);
            }
            ps.setObject(2, status.toString(), Types.OTHER);
            ps.setLong(3, idRealizacao);
            ps.executeUpdate();
        } catch (SQLException ex) {
            Logger.getLogger(PgRealizacaoAvaliacaoDAO.class.getName()).log(Level.SEVERE, "DAO", ex);
            throw new SQLException("Erro ao finalizar realização de avaliação.", ex);
        }
    }


    @Override
    public Optional<RealizacaoAvaliacao> read(long idRealizacao) throws SQLException {
        String sql = "SELECT ra.*, a.titulo, a.tempo_disponivel_minutos, alu.id_usuario, alu.nome " +
                "FROM realizacao_avaliacao ra " +
                "JOIN avaliacao a ON ra.id_avaliacao = a.id_avaliacao " +
                "JOIN aluno al ON ra.id_aluno = al.id_usuario " +
                "JOIN usuario alu ON al.id_usuario = alu.id_usuario " +
                "WHERE ra.id_realizacao = ?;";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, idRealizacao);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRowToRealizacao(rs));
                }
            }
        } catch (SQLException ex) {
            Logger.getLogger(PgRealizacaoAvaliacaoDAO.class.getName()).log(Level.SEVERE, "DAO", ex);
            throw new SQLException("Erro ao ler realização.", ex);
        }
        return Optional.empty();
    }


    @Override
    public List<RealizacaoAvaliacao> findDisponiveisByAluno(long idAluno) throws SQLException {
        List<RealizacaoAvaliacao> realizacoes = new ArrayList<>();
        String sql = "SELECT ra.*, a.titulo, a.tempo_disponivel_minutos, alu.id_usuario, alu.nome " +
                "FROM realizacao_avaliacao ra " +
                "JOIN avaliacao a ON ra.id_avaliacao = a.id_avaliacao " +
                "JOIN aluno al ON ra.id_aluno = al.id_usuario " +
                "JOIN usuario alu ON al.id_usuario = alu.id_usuario " +
                "WHERE ra.id_aluno = ? ORDER BY a.data_hora_disponibilizacao DESC";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, idAluno);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    realizacoes.add(mapRowToRealizacao(rs));
                }
            }
        } catch (SQLException ex) {
            Logger.getLogger(PgRealizacaoAvaliacaoDAO.class.getName()).log(Level.SEVERE, "DAO", ex);
            throw new SQLException("Erro ao listar realizações do aluno.", ex);
        }
        return realizacoes;
    }


    @Override
    public List<RealizacaoAvaliacao> findByAvaliacao(long idAvaliacao) throws SQLException {
        List<RealizacaoAvaliacao> realizacoes = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(FIND_BY_AVALIACAO_QUERY)) {
            ps.setLong(1, idAvaliacao);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {

                    realizacoes.add(mapRowToRealizacao(rs));
                }
            }
        } catch (SQLException ex) {
            Logger.getLogger(PgRealizacaoAvaliacaoDAO.class.getName()).log(Level.SEVERE, "DAO", ex);
            throw new SQLException("Erro ao listar realizações da avaliação.", ex);
        }
        return realizacoes;
    }

    private RealizacaoAvaliacao mapRowToRealizacao(ResultSet rs) throws SQLException {
        RealizacaoAvaliacao realizacao = new RealizacaoAvaliacao();
        realizacao.setIdRealizacao(rs.getLong("id_realizacao"));

        Timestamp inicio = rs.getTimestamp("data_hora_inicio");
        if(inicio != null) realizacao.setDataHoraInicio(inicio.toLocalDateTime());

        Timestamp fim = rs.getTimestamp("data_hora_fim");
        if(fim != null) realizacao.setDataHoraFim(fim.toLocalDateTime());

        realizacao.setNotaObtidaTotal(rs.getBigDecimal("nota_obtida_total"));
        realizacao.setStatusRealizacao(StatusRealizacaoEnum.fromString(rs.getString("status_realizacao")));

        Avaliacao avaliacao = new Avaliacao();
        avaliacao.setIdAvaliacao(rs.getLong("id_avaliacao"));
        avaliacao.setTitulo(rs.getString("titulo"));
        avaliacao.setTempoDisponivelMinutos(rs.getInt("tempo_disponivel_minutos"));
        realizacao.setAvaliacao(avaliacao);

        Aluno aluno = new Aluno();
        aluno.setIdUsuario(rs.getLong("id_usuario"));
        aluno.setNome(rs.getString("nome"));
        realizacao.setAluno(aluno);

        return realizacao;
    }





}