package dao;


import java.sql.Connection;
import java.sql.SQLException;
import jdbc.ConnectionFactory;

public abstract class DAOFactory implements AutoCloseable {

    protected Connection connection;

    public static DAOFactory getInstance() throws SQLException {
        Connection connection = ConnectionFactory.getInstance().getConnection();
        return new PgDAOFactory(connection);
    }

    public void beginTransaction() throws SQLException {
        try {
            connection.setAutoCommit(false);
        } catch (SQLException ex) {
            System.err.println(ex.getMessage());
            throw new SQLException("Erro ao abrir transação.", ex);
        }
    }

    public void commitTransaction() throws SQLException {
        try {
            connection.commit();
        } catch (SQLException ex) {
            System.err.println(ex.getMessage());
            throw new SQLException("Erro ao finalizar transação.", ex);
        }
    }

    public void rollbackTransaction() throws SQLException {
        try {
            connection.rollback();
        } catch (SQLException ex) {
            System.err.println(ex.getMessage());
            throw new SQLException("Erro ao executar transação.", ex);
        }
    }

    public void endTransaction() throws SQLException {
        try {
            connection.setAutoCommit(true);
        } catch (SQLException ex) {
            System.err.println(ex.getMessage());
            throw new SQLException("Erro ao finalizar transação.", ex);
        }
    }

    public void closeConnection() throws SQLException {
        try {
            connection.close();
        } catch (SQLException ex) {
            System.err.println(ex.getMessage());
            throw new SQLException("Erro ao fechar conexão ao banco de dados.", ex);
        }
    }

    @Override
    public void close() throws SQLException {
        closeConnection();
    }

    public abstract UsuarioDAO getUsuarioDAO();

    public abstract DisciplinaDAO getDisciplinaDAO();

    public abstract ProfessorDAO getProfessorDAO();

    public abstract AlunoDAO getAlunoDAO();

    public abstract TurmaDAO getTurmaDAO();

    public abstract QuestaoDAO getQuestaoDAO();

    public abstract BimestreDAO getBimestreDAO();

    public abstract AvaliacaoDAO getAvaliacaoDAO();

    public abstract InscricaoAlunoTurmaDAO getInscricaoAlunoTurmaDAO();

    public abstract RealizacaoAvaliacaoDAO getRealizacaoAvaliacaoDAO();

    public abstract RespostaAlunoDAO getRespostaAlunoDAO();

    public abstract AdministradorDAO getAdministradorDAO();
}