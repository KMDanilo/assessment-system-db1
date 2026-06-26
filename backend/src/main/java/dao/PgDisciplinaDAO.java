package dao;

import model.Disciplina;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

public class PgDisciplinaDAO implements DisciplinaDAO {

    private final Connection connection;

    private static final String CREATE_QUERY = "INSERT INTO DISCIPLINA(Nome_Disciplina, Descricao, Qtd_Horas_Semestre_Padrao) VALUES (?, ?, ?);";
    private static final String READ_QUERY = "SELECT * FROM DISCIPLINA WHERE ID_Disciplina = ?;";
    private static final String UPDATE_QUERY = "UPDATE DISCIPLINA SET Nome_Disciplina = ?, Descricao = ?, Qtd_Horas_Semestre_Padrao = ? WHERE ID_Disciplina = ?;";
    private static final String DELETE_QUERY = "DELETE FROM DISCIPLINA WHERE ID_Disciplina = ?;";
    private static final String ALL_QUERY = "SELECT * FROM DISCIPLINA ORDER BY Nome_Disciplina;";

    public PgDisciplinaDAO(Connection connection) {
        this.connection = connection;
    }

    @Override
    public Disciplina create(Disciplina disciplina) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(CREATE_QUERY, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, disciplina.getNomeDisciplina());
            statement.setString(2, disciplina.getDescricao());
            statement.setInt(3, disciplina.getQtdHorasSemestrePadrao());

            if (statement.executeUpdate() == 1) {
                try (ResultSet rs = statement.getGeneratedKeys()) {
                    if (rs.next()) {
                        disciplina.setIdDisciplina(rs.getLong(1));
                    }
                }
            }
            return disciplina;
        } catch (SQLException ex) {
            Logger.getLogger(PgDisciplinaDAO.class.getName()).log(Level.SEVERE, "DAO", ex);
            if ("23505".equals(ex.getSQLState())) {
                throw new SQLException("Erro ao criar disciplina: nome da disciplina já existe.", ex);
            }
            throw new SQLException("Erro ao criar disciplina.", ex);
        }
    }

    @Override
    public Optional<Disciplina> read(Long id) throws SQLException {
        Disciplina disciplina = null;
        try (PreparedStatement statement = connection.prepareStatement(READ_QUERY)) {
            statement.setLong(1, id);
            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    disciplina = new Disciplina();
                    disciplina.setIdDisciplina(result.getLong("ID_Disciplina"));
                    disciplina.setNomeDisciplina(result.getString("Nome_Disciplina"));
                    disciplina.setDescricao(result.getString("Descricao"));
                    disciplina.setQtdHorasSemestrePadrao(result.getInt("Qtd_Horas_Semestre_Padrao"));
                }
            }
        } catch (SQLException ex) {
            Logger.getLogger(PgDisciplinaDAO.class.getName()).log(Level.SEVERE, "DAO", ex);
            throw new SQLException("Erro ao ler disciplina.", ex);
        }
        return Optional.ofNullable(disciplina);
    }

    @Override
    public void update(Disciplina disciplina) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(UPDATE_QUERY)) {
            statement.setString(1, disciplina.getNomeDisciplina());
            statement.setString(2, disciplina.getDescricao());
            statement.setInt(3, disciplina.getQtdHorasSemestrePadrao());
            statement.setLong(4, disciplina.getIdDisciplina());

            if (statement.executeUpdate() < 1) {
                throw new SQLException("Erro ao atualizar: disciplina não encontrada.");
            }
        } catch (SQLException ex) {
            Logger.getLogger(PgDisciplinaDAO.class.getName()).log(Level.SEVERE, "DAO", ex);
            if ("23505".equals(ex.getSQLState())) {
                throw new SQLException("Erro ao atualizar disciplina: nome da disciplina já existe.", ex);
            }
            throw new SQLException("Erro ao atualizar disciplina.", ex);
        }
    }

    @Override
    public void delete(Long id) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(DELETE_QUERY)) {
            statement.setLong(1, id);
            if (statement.executeUpdate() < 1) {
                throw new SQLException("Erro ao excluir: disciplina não encontrada.");
            }
        } catch (SQLException ex) {
            Logger.getLogger(PgDisciplinaDAO.class.getName()).log(Level.SEVERE, "DAO", ex);
            throw new SQLException("Erro ao excluir disciplina.", ex);
        }
    }

    @Override
    public List<Disciplina> all() throws SQLException {
        List<Disciplina> disciplinas = new ArrayList<>();
        try (Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery(ALL_QUERY)) {
            while (result.next()) {
                Disciplina disciplina = new Disciplina();
                disciplina.setIdDisciplina(result.getLong("ID_Disciplina"));
                disciplina.setNomeDisciplina(result.getString("Nome_Disciplina"));
                disciplina.setDescricao(result.getString("Descricao"));
                disciplina.setQtdHorasSemestrePadrao(result.getInt("Qtd_Horas_Semestre_Padrao"));
                disciplinas.add(disciplina);
            }
        } catch (SQLException ex) {
            Logger.getLogger(PgDisciplinaDAO.class.getName()).log(Level.SEVERE, "DAO", ex);
            throw new SQLException("Erro ao listar disciplinas.", ex);
        }
        return disciplinas;
    }
}