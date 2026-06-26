package dao;

import model.Aluno;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

public class PgAlunoDAO implements AlunoDAO {

    private final Connection connection;

    private static final String CREATE_USUARIO_QUERY = "INSERT INTO USUARIO(Nome, Email, Senha) VALUES (?, ?, md5(?));";
    private static final String CREATE_ALUNO_QUERY = "INSERT INTO ALUNO(ID_Usuario, Matricula) VALUES (?, ?);";
    private static final String READ_QUERY = "SELECT u.ID_Usuario, u.Nome, u.Email, a.Matricula FROM USUARIO u JOIN ALUNO a ON u.ID_Usuario = a.ID_Usuario WHERE u.ID_Usuario = ?;";
    private static final String UPDATE_QUERY = "UPDATE USUARIO SET Nome = ?, Email = ? WHERE ID_Usuario = ?;";
    private static final String UPDATE_ALUNO_QUERY = "UPDATE ALUNO SET Matricula = ? WHERE ID_Usuario = ?;";
    private static final String DELETE_QUERY = "DELETE FROM USUARIO WHERE ID_Usuario = ?;";
    private static final String ALL_QUERY = "SELECT u.ID_Usuario, u.Nome, u.Email, a.Matricula FROM USUARIO u JOIN ALUNO a ON u.ID_Usuario = a.ID_Usuario ORDER BY u.Nome;";

    public PgAlunoDAO(Connection connection) {
        this.connection = connection;
    }

    @Override
    public Aluno create(Aluno aluno) throws SQLException {
        try {
            connection.setAutoCommit(false);
            try (PreparedStatement statement = connection.prepareStatement(CREATE_USUARIO_QUERY, Statement.RETURN_GENERATED_KEYS)) {
                statement.setString(1, aluno.getNome());
                statement.setString(2, aluno.getEmail());
                statement.setString(3, aluno.getSenha());
                statement.executeUpdate();
                try (ResultSet rs = statement.getGeneratedKeys()) {
                    if (rs.next()) {
                        aluno.setIdUsuario(rs.getLong(1));
                    } else {
                        throw new SQLException("Falha ao obter o ID do usuário criado.");
                    }
                }
            }
            try (PreparedStatement statement = connection.prepareStatement(CREATE_ALUNO_QUERY)) {
                statement.setLong(1, aluno.getIdUsuario());
                statement.setString(2, aluno.getMatricula());
                statement.executeUpdate();
            }
            connection.commit();
            return aluno;
        } catch (SQLException ex) {
            Logger.getLogger(PgAlunoDAO.class.getName()).log(Level.SEVERE, "DAO", ex);
            connection.rollback();
            if ("23505".equals(ex.getSQLState())) {
                throw new SQLException("Erro ao criar aluno: o e-mail ou matrícula já existe.", ex);
            }
            throw new SQLException("Erro ao criar aluno.", ex);
        } finally {
            connection.setAutoCommit(true);
        }
    }

    @Override
    public Optional<Aluno> read(Long id) throws SQLException {
        Aluno aluno = null;
        try (PreparedStatement statement = connection.prepareStatement(READ_QUERY)) {
            statement.setLong(1, id);
            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    aluno = new Aluno();
                    aluno.setIdUsuario(result.getLong("ID_Usuario"));
                    aluno.setNome(result.getString("Nome"));
                    aluno.setEmail(result.getString("Email"));
                    aluno.setMatricula(result.getString("Matricula"));
                }
            }
        } catch (SQLException ex) {
            Logger.getLogger(PgAlunoDAO.class.getName()).log(Level.SEVERE, "DAO", ex);
            throw new SQLException("Erro ao ler aluno.", ex);
        }
        return Optional.ofNullable(aluno);
    }

    @Override
    public void update(Aluno aluno) throws SQLException {
        try {
            connection.setAutoCommit(false);
            try (PreparedStatement statement = connection.prepareStatement(UPDATE_QUERY)) {
                statement.setString(1, aluno.getNome());
                statement.setString(2, aluno.getEmail());
                statement.setLong(3, aluno.getIdUsuario());
                if (statement.executeUpdate() < 1) throw new SQLException("Erro ao atualizar: aluno não encontrado.");
            }
            try (PreparedStatement statement = connection.prepareStatement(UPDATE_ALUNO_QUERY)) {
                statement.setString(1, aluno.getMatricula());
                statement.setLong(2, aluno.getIdUsuario());
                if (statement.executeUpdate() < 1) throw new SQLException("Erro ao atualizar: aluno não encontrado.");
            }
            connection.commit();
        } catch (SQLException ex) {
            Logger.getLogger(PgAlunoDAO.class.getName()).log(Level.SEVERE, "DAO", ex);
            connection.rollback();
            if ("23505".equals(ex.getSQLState())) {
                throw new SQLException("Erro ao atualizar aluno: o e-mail ou matrícula já existe.", ex);
            }
            throw new SQLException("Erro ao atualizar aluno.", ex);
        } finally {
            connection.setAutoCommit(true);
        }
    }

    @Override
    public void delete(Long id) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(DELETE_QUERY)) {
            statement.setLong(1, id);
            if (statement.executeUpdate() < 1) throw new SQLException("Erro ao excluir: aluno não encontrado.");
        } catch (SQLException ex) {
            Logger.getLogger(PgAlunoDAO.class.getName()).log(Level.SEVERE, "DAO", ex);
            throw new SQLException("Erro ao excluir aluno.", ex);
        }
    }

    @Override
    public List<Aluno> all() throws SQLException {
        List<Aluno> alunos = new ArrayList<>();
        try (Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery(ALL_QUERY)) {
            while (result.next()) {
                Aluno aluno = new Aluno();
                aluno.setIdUsuario(result.getLong("ID_Usuario"));
                aluno.setNome(result.getString("Nome"));
                aluno.setEmail(result.getString("Email"));
                aluno.setMatricula(result.getString("Matricula"));
                alunos.add(aluno);
            }
        } catch (SQLException ex) {
            Logger.getLogger(PgAlunoDAO.class.getName()).log(Level.SEVERE, "DAO", ex);
            throw new SQLException("Erro ao listar alunos.", ex);
        }
        return alunos;
    }
}