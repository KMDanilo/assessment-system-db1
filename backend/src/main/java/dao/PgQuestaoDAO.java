package dao;

import model.OpcaoQuestao;
import model.Professor;
import model.Questao;
import model.TipoQuestaoEnum;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

public class PgQuestaoDAO implements QuestaoDAO {

    private final Connection connection;

    private static final String CREATE_QUESTAO_QUERY = "INSERT INTO QUESTAO(Enunciado, Tipo_Questao, ID_Professor_Criador, Gabarito_Descritivo) VALUES (?, ?, ?, ?);";
    private static final String CREATE_OPCAO_QUERY = "INSERT INTO OPCAO_QUESTAO(ID_Questao, Texto_Opcao, Correta) VALUES (?, ?, ?);";
    private static final String READ_QUERY = "SELECT q.*, u.Nome AS Nome_Professor FROM QUESTAO q JOIN USUARIO u ON q.ID_Professor_Criador = u.ID_Usuario WHERE q.ID_Questao = ?;";
    private static final String READ_OPCOES_QUERY = "SELECT * FROM OPCAO_QUESTAO WHERE ID_Questao = ?;";
    private static final String ALL_QUERY = "SELECT q.*, u.Nome AS Nome_Professor FROM QUESTAO q JOIN USUARIO u ON q.ID_Professor_Criador = u.ID_Usuario ORDER BY q.ID_Questao DESC;";
    private static final String UPDATE_QUESTAO_QUERY = "UPDATE QUESTAO SET Enunciado = ?, Tipo_Questao = ?, ID_Professor_Criador = ?, Gabarito_Descritivo = ? WHERE ID_Questao = ?;";
    private static final String DELETE_OPCOES_QUERY = "DELETE FROM OPCAO_QUESTAO WHERE ID_Questao = ?;";
    private static final String DELETE_QUESTAO_QUERY = "DELETE FROM QUESTAO WHERE ID_Questao = ?;";
    private static final String DELETE_FROM_AVALIACAO_QUESTAO_QUERY = "DELETE FROM avaliacao_questao WHERE id_questao = ?;";
    private static final String DELETE_FROM_RESPOSTA_ALUNO_QUERY = "DELETE FROM resposta_aluno WHERE id_questao = ?;";


    public PgQuestaoDAO(Connection connection) {
        this.connection = connection;
    }

    @Override
    public Questao create(Questao questao) throws SQLException {
        try {
            connection.setAutoCommit(false);

            try (PreparedStatement ps = connection.prepareStatement(CREATE_QUESTAO_QUERY, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, questao.getEnunciado());
                ps.setObject(2, questao.getTipoQuestao(), Types.OTHER);
                ps.setLong(3, questao.getProfessorCriador().getIdUsuario());
                ps.setString(4, questao.getGabaritoDescritivo());
                ps.executeUpdate();

                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        questao.setIdQuestao(rs.getLong(1));
                    }
                }
            }

            if (questao.getTipoQuestao() == TipoQuestaoEnum.OBJETIVA && questao.getOpcoes() != null) {
                try (PreparedStatement psOpcao = connection.prepareStatement(CREATE_OPCAO_QUERY)) {
                    for (OpcaoQuestao opcao : questao.getOpcoes()) {
                        psOpcao.setLong(1, questao.getIdQuestao());
                        psOpcao.setString(2, opcao.getTextoOpcao());
                        psOpcao.setBoolean(3, opcao.isCorreta());
                        psOpcao.addBatch();
                    }
                    psOpcao.executeBatch();
                }
            }
            connection.commit();
            return questao;
        } catch (SQLException e) {
            connection.rollback();
            Logger.getLogger(PgQuestaoDAO.class.getName()).log(Level.SEVERE, "DAO", e);
            throw new SQLException("Erro ao criar questão.", e);
        } finally {
            connection.setAutoCommit(true);
        }
    }

    @Override
    public Optional<Questao> read(Long id) throws SQLException {
        Questao questao = null;
        try (PreparedStatement ps = connection.prepareStatement(READ_QUERY)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    questao = mapRowToQuestao(rs);
                    if (questao.getTipoQuestao() == TipoQuestaoEnum.OBJETIVA) {
                        try (PreparedStatement psOpcoes = connection.prepareStatement(READ_OPCOES_QUERY)) {
                            psOpcoes.setLong(1, id);
                            try (ResultSet rsOpcoes = psOpcoes.executeQuery()) {
                                List<OpcaoQuestao> opcoes = new ArrayList<>();
                                while (rsOpcoes.next()) {
                                    OpcaoQuestao opcao = new OpcaoQuestao();
                                    opcao.setIdOpcao(rsOpcoes.getLong("ID_Opcao"));
                                    opcao.setIdQuestao(rsOpcoes.getLong("ID_Questao"));
                                    opcao.setTextoOpcao(rsOpcoes.getString("Texto_Opcao"));
                                    opcao.setCorreta(rsOpcoes.getBoolean("Correta"));
                                    opcoes.add(opcao);
                                }
                                questao.setOpcoes(opcoes);
                            }
                        }
                    }
                }
            }
        } catch (SQLException ex) {
            Logger.getLogger(PgQuestaoDAO.class.getName()).log(Level.SEVERE, "DAO", ex);
            throw new SQLException("Erro ao ler questão.", ex);
        }
        return Optional.ofNullable(questao);
    }

    @Override
    public void update(Questao questao) throws SQLException {
        try {
            connection.setAutoCommit(false);

            try (PreparedStatement ps = connection.prepareStatement(UPDATE_QUESTAO_QUERY)) {
                ps.setString(1, questao.getEnunciado());
                ps.setObject(2, questao.getTipoQuestao(), Types.OTHER);
                ps.setLong(3, questao.getProfessorCriador().getIdUsuario());
                ps.setString(4, questao.getGabaritoDescritivo());
                ps.setLong(5, questao.getIdQuestao());
                ps.executeUpdate();
            }

            try(PreparedStatement psDelete = connection.prepareStatement(DELETE_OPCOES_QUERY)) {
                psDelete.setLong(1, questao.getIdQuestao());
                psDelete.executeUpdate();
            }

            if (questao.getTipoQuestao() == TipoQuestaoEnum.OBJETIVA && questao.getOpcoes() != null) {
                try (PreparedStatement psOpcao = connection.prepareStatement(CREATE_OPCAO_QUERY)) {
                    for (OpcaoQuestao opcao : questao.getOpcoes()) {
                        psOpcao.setLong(1, questao.getIdQuestao());
                        psOpcao.setString(2, opcao.getTextoOpcao());
                        psOpcao.setBoolean(3, opcao.isCorreta());
                        psOpcao.addBatch();
                    }
                    psOpcao.executeBatch();
                }
            }
            connection.commit();
        } catch (SQLException e) {
            connection.rollback();
            Logger.getLogger(PgQuestaoDAO.class.getName()).log(Level.SEVERE, "DAO", e);
            throw new SQLException("Erro ao atualizar questão.", e);
        } finally {
            connection.setAutoCommit(true);
        }
    }

    @Override
    public void delete(Long id) throws SQLException {
        try {
            connection.setAutoCommit(false);

            try (PreparedStatement psRespostas = connection.prepareStatement(DELETE_FROM_RESPOSTA_ALUNO_QUERY)) {
                psRespostas.setLong(1, id);
                psRespostas.executeUpdate();
            }

            try (PreparedStatement psAvaliacao = connection.prepareStatement(DELETE_FROM_AVALIACAO_QUESTAO_QUERY)) {
                psAvaliacao.setLong(1, id);
                psAvaliacao.executeUpdate();
            }

            try (PreparedStatement psOpcoes = connection.prepareStatement(DELETE_OPCOES_QUERY)) {
                psOpcoes.setLong(1, id);
                psOpcoes.executeUpdate();
            }

            try (PreparedStatement psQuestao = connection.prepareStatement(DELETE_QUESTAO_QUERY)) {
                psQuestao.setLong(1, id);
                if (psQuestao.executeUpdate() < 1) {
                    throw new SQLException("Erro ao excluir: questão não encontrada.");
                }
            }

            connection.commit();
        } catch (SQLException ex) {
            connection.rollback();
            Logger.getLogger(PgQuestaoDAO.class.getName()).log(Level.SEVERE, "DAO", ex);
            throw new SQLException("Erro ao excluir questão.", ex);
        } finally {
            connection.setAutoCommit(true);
        }
    }

    @Override
    public List<Questao> all() throws SQLException {
        List<Questao> questoes = new ArrayList<>();
        try (Statement statement = connection.createStatement();
             ResultSet rs = statement.executeQuery(ALL_QUERY)) {
            while (rs.next()) {
                questoes.add(mapRowToQuestao(rs));
            }
        } catch (SQLException ex) {
            Logger.getLogger(PgQuestaoDAO.class.getName()).log(Level.SEVERE, "DAO", ex);
            throw new SQLException("Erro ao listar questões.", ex);
        }
        return questoes;
    }

    private Questao mapRowToQuestao(ResultSet rs) throws SQLException {
        Questao questao = new Questao();
        questao.setIdQuestao(rs.getLong("ID_Questao"));
        questao.setEnunciado(rs.getString("Enunciado"));
        questao.setTipoQuestao(TipoQuestaoEnum.fromString(rs.getString("Tipo_Questao")));
        questao.setGabaritoDescritivo(rs.getString("Gabarito_Descritivo"));

        Professor professor = new Professor();
        professor.setIdUsuario(rs.getLong("ID_Professor_Criador"));
        professor.setNome(rs.getString("Nome_Professor"));
        questao.setProfessorCriador(professor);

        return questao;
    }

    @Override
    public List<Questao> findByAvaliacaoId(long idAvaliacao) throws SQLException {
        List<Questao> questoes = new ArrayList<>();
        String sql = "SELECT q.*, u.nome as nome_professor FROM questao q " +
                "JOIN avaliacao_questao aq ON q.id_questao = aq.id_questao " +
                "JOIN usuario u ON q.id_professor_criador = u.id_usuario " +
                "WHERE aq.id_avaliacao = ? ORDER BY q.id_questao;";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, idAvaliacao);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Questao questao = mapRowToQuestao(rs);
                    if (questao.getTipoQuestao() == TipoQuestaoEnum.OBJETIVA) {
                        try (PreparedStatement psOpcoes = connection.prepareStatement(READ_OPCOES_QUERY)) {
                            psOpcoes.setLong(1, questao.getIdQuestao());
                            try (ResultSet rsOpcoes = psOpcoes.executeQuery()) {
                                List<OpcaoQuestao> opcoes = new ArrayList<>();
                                while (rsOpcoes.next()) {
                                    OpcaoQuestao opcao = new OpcaoQuestao();
                                    opcao.setIdOpcao(rsOpcoes.getLong("id_opcao"));
                                    opcao.setIdQuestao(rsOpcoes.getLong("id_questao"));
                                    opcao.setTextoOpcao(rsOpcoes.getString("texto_opcao"));
                                    opcao.setCorreta(rsOpcoes.getBoolean("correta"));
                                    opcoes.add(opcao);
                                }
                                questao.setOpcoes(opcoes);
                            }
                        }
                    }
                    questoes.add(questao);
                }
            }
        } catch (SQLException ex) {
            Logger.getLogger(PgQuestaoDAO.class.getName()).log(Level.SEVERE, "DAO", ex);
            throw new SQLException("Erro ao buscar questões da avaliação.", ex);
        }
        return questoes;
    }

    @Override
    public List<Questao> findByProfessor(long idProfessor) throws SQLException {
        List<Questao> questoes = new ArrayList<>();
        String sql = "SELECT q.*, u.Nome AS Nome_Professor FROM QUESTAO q JOIN USUARIO u ON q.ID_Professor_Criador = u.ID_Usuario WHERE q.ID_Professor_Criador = ? ORDER BY q.ID_Questao DESC;";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, idProfessor);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    questoes.add(mapRowToQuestao(rs));
                }
            }
        } catch (SQLException ex) {
            Logger.getLogger(PgQuestaoDAO.class.getName()).log(Level.SEVERE, "DAO", ex);
            throw new SQLException("Erro ao listar questões por professor.", ex);
        }
        return questoes;
    }
}