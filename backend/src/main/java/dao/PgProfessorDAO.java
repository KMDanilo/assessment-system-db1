package dao;

import model.Professor;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

public class PgProfessorDAO implements ProfessorDAO {

    private final Connection connection;

    private static final String CREATE_USUARIO_QUERY = "INSERT INTO USUARIO(Nome, Email, Senha) VALUES (?, ?, md5(?));";
    private static final String CREATE_PROFESSOR_QUERY = "INSERT INTO PROFESSOR(ID_Usuario) VALUES (?);";
    private static final String READ_QUERY = "SELECT u.ID_Usuario, u.Nome, u.Email FROM USUARIO u JOIN PROFESSOR p ON u.ID_Usuario = p.ID_Usuario WHERE u.ID_Usuario = ?;";
    private static final String UPDATE_QUERY = "UPDATE USUARIO SET Nome = ?, Email = ? WHERE ID_Usuario = ?;";
    private static final String DELETE_QUERY = "DELETE FROM USUARIO WHERE ID_Usuario = ?;";
    private static final String ALL_QUERY = "SELECT u.ID_Usuario, u.Nome, u.Email FROM USUARIO u JOIN PROFESSOR p ON u.ID_Usuario = p.ID_Usuario ORDER BY u.Nome;";

    public PgProfessorDAO(Connection connection) {
        this.connection = connection;
    }

    @Override
    public Professor create(Professor professor) throws SQLException {
        try {
            connection.setAutoCommit(false);

            try (PreparedStatement statement = connection.prepareStatement(CREATE_USUARIO_QUERY, Statement.RETURN_GENERATED_KEYS)) {
                statement.setString(1, professor.getNome());
                statement.setString(2, professor.getEmail());
                statement.setString(3, professor.getSenha());
                statement.executeUpdate();

                try (ResultSet rs = statement.getGeneratedKeys()) {
                    if (rs.next()) {
                        professor.setIdUsuario(rs.getLong(1));
                    } else {
                        throw new SQLException("Falha ao obter o ID do usuário criado.");
                    }
                }
            }

            try (PreparedStatement statement = connection.prepareStatement(CREATE_PROFESSOR_QUERY)) {
                statement.setLong(1, professor.getIdUsuario());
                statement.executeUpdate();
            }

            connection.commit();
            return professor;

        } catch (SQLException ex) {
            Logger.getLogger(PgProfessorDAO.class.getName()).log(Level.SEVERE, "DAO", ex);
            connection.rollback();
            if ("23505".equals(ex.getSQLState())) {
                throw new SQLException("Erro ao criar professor: o e-mail já existe.", ex);
            }
            throw new SQLException("Erro ao criar professor.", ex);
        } finally {
            connection.setAutoCommit(true);
        }
    }

    @Override
    public Optional<Professor> read(Long id) throws SQLException {
        Professor professor = null;
        try (PreparedStatement statement = connection.prepareStatement(READ_QUERY)) {
            statement.setLong(1, id);
            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    professor = new Professor();
                    professor.setIdUsuario(result.getLong("ID_Usuario"));
                    professor.setNome(result.getString("Nome"));
                    professor.setEmail(result.getString("Email"));
                }
            }
        } catch (SQLException ex) {
            Logger.getLogger(PgProfessorDAO.class.getName()).log(Level.SEVERE, "DAO", ex);
            throw new SQLException("Erro ao ler professor.", ex);
        }
        return Optional.ofNullable(professor);
    }

    @Override
    public void update(Professor professor) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(UPDATE_QUERY)) {
            statement.setString(1, professor.getNome());
            statement.setString(2, professor.getEmail());
            statement.setLong(3, professor.getIdUsuario());
            if (statement.executeUpdate() < 1) {
                throw new SQLException("Erro ao atualizar: professor não encontrado.");
            }
        } catch (SQLException ex) {
            Logger.getLogger(PgProfessorDAO.class.getName()).log(Level.SEVERE, "DAO", ex);
            if ("23505".equals(ex.getSQLState())) {
                throw new SQLException("Erro ao atualizar professor: o e-mail já existe.", ex);
            }
            throw new SQLException("Erro ao atualizar professor.", ex);
        }
    }

    @Override
    public void delete(Long id) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(DELETE_QUERY)) {
            statement.setLong(1, id);
            if (statement.executeUpdate() < 1) {
                throw new SQLException("Erro ao excluir: professor não encontrado.");
            }
        } catch (SQLException ex) {
            Logger.getLogger(PgProfessorDAO.class.getName()).log(Level.SEVERE, "DAO", ex);
            throw new SQLException("Erro ao excluir professor.", ex);
        }
    }

    @Override
    public List<Professor> all() throws SQLException {
        List<Professor> professores = new ArrayList<>();
        try (Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery(ALL_QUERY)) {
            while (result.next()) {
                Professor professor = new Professor();
                professor.setIdUsuario(result.getLong("ID_Usuario"));
                professor.setNome(result.getString("Nome"));
                professor.setEmail(result.getString("Email"));
                professores.add(professor);
            }
        } catch (SQLException ex) {
            Logger.getLogger(PgProfessorDAO.class.getName()).log(Level.SEVERE, "DAO", ex);
            throw new SQLException("Erro ao listar professores.", ex);
        }
        return professores;
    }
}