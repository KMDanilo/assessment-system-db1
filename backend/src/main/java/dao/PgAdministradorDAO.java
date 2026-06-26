package dao;

import model.Administrador;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

public class PgAdministradorDAO implements AdministradorDAO {

    private final Connection connection;
    private static final String CREATE_USUARIO_QUERY = "insert into usuario(nome, email, senha) values (?, ?, md5(?));";
    private static final String CREATE_ADMINISTRADOR_QUERY = "insert into administrador(id_usuario) values (?);";
    private static final String READ_QUERY = "select u.id_usuario, u.nome, u.email from usuario u join administrador a on u.id_usuario = a.id_usuario where u.id_usuario = ?;";
    private static final String UPDATE_QUERY = "update usuario set nome = ?, email = ? where id_usuario = ?;";
    private static final String DELETE_QUERY = "delete from usuario where id_usuario = ?;";
    private static final String ALL_QUERY = "select u.id_usuario, u.nome, u.email from usuario u join administrador a on u.id_usuario = a.id_usuario order by u.nome;";

    public PgAdministradorDAO(Connection connection) {
        this.connection = connection;
    }

    @Override
    public Administrador create(Administrador administrador) throws SQLException {

        try {
            connection.setAutoCommit(false);

            try (PreparedStatement statement = connection.prepareStatement(CREATE_USUARIO_QUERY, Statement.RETURN_GENERATED_KEYS)) {
                statement.setString(1, administrador.getNome());
                statement.setString(2, administrador.getEmail());
                statement.setString(3, administrador.getSenha());
                statement.executeUpdate();

                try (ResultSet rs = statement.getGeneratedKeys()) {
                    if (rs.next()) {
                        administrador.setIdUsuario(rs.getLong(1));
                    } else {
                        throw new SQLException("Falha ao obter o ID do usuário criado.");
                    }
                }
            }

            try (PreparedStatement statement = connection.prepareStatement(CREATE_ADMINISTRADOR_QUERY)) {
                statement.setLong(1, administrador.getIdUsuario());
                statement.executeUpdate();
            }

            connection.commit();
            return administrador;

        } catch (SQLException ex) {
            Logger.getLogger(PgAdministradorDAO.class.getName()).log(Level.SEVERE, "DAO", ex);
            connection.rollback();
            if ("23505".equals(ex.getSQLState())) {
                throw new SQLException("Erro ao criar administrador: o e-mail já existe.", ex);
            }
            throw new SQLException("Erro ao criar administrador.", ex);
        } finally {
            connection.setAutoCommit(true);
        }
    }

    @Override
    public Optional<Administrador> read(Long id) throws SQLException {
        Administrador administrador = null;
        try (PreparedStatement statement = connection.prepareStatement(READ_QUERY)) {
            statement.setLong(1, id);
            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    administrador = new Administrador();
                    administrador.setIdUsuario(result.getLong("id_usuario"));
                    administrador.setNome(result.getString("nome"));
                    administrador.setEmail(result.getString("email"));
                }
            }
        } catch (SQLException ex) {
            Logger.getLogger(PgAdministradorDAO.class.getName()).log(Level.SEVERE, "DAO", ex);
            throw new SQLException("Erro ao ler administrador.", ex);
        }
        return Optional.ofNullable(administrador);
    }

    @Override
    public void update(Administrador administrador) throws SQLException {

        try (PreparedStatement statement = connection.prepareStatement(UPDATE_QUERY)) {
            statement.setString(1, administrador.getNome());
            statement.setString(2, administrador.getEmail());
            statement.setLong(3, administrador.getIdUsuario());
            if (statement.executeUpdate() < 1) {
                throw new SQLException("Erro ao atualizar: administrador não encontrado.");
            }
        } catch (SQLException ex) {
            Logger.getLogger(PgAdministradorDAO.class.getName()).log(Level.SEVERE, "DAO", ex);
            if ("23505".equals(ex.getSQLState())) {
                throw new SQLException("Erro ao atualizar administrador: o e-mail já existe.", ex);
            }
            throw new SQLException("Erro ao atualizar administrador.", ex);
        }
    }

    @Override
    public void delete(Long id) throws SQLException {

        try (PreparedStatement statement = connection.prepareStatement(DELETE_QUERY)) {
            statement.setLong(1, id);
            if (statement.executeUpdate() < 1) {
                throw new SQLException("Erro ao excluir: administrador não encontrado.");
            }
        } catch (SQLException ex) {
            Logger.getLogger(PgAdministradorDAO.class.getName()).log(Level.SEVERE, "DAO", ex);
            throw new SQLException("Erro ao excluir administrador.", ex);
        }
    }

    @Override
    public List<Administrador> all() throws SQLException {
        List<Administrador> administradores = new ArrayList<>();
        try (Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery(ALL_QUERY)) {
            while (result.next()) {
                Administrador administrador = new Administrador();
                administrador.setIdUsuario(result.getLong("id_usuario"));
                administrador.setNome(result.getString("nome"));
                administrador.setEmail(result.getString("email"));
                administradores.add(administrador);
            }
        } catch (SQLException ex) {
            Logger.getLogger(PgAdministradorDAO.class.getName()).log(Level.SEVERE, "DAO", ex);
            throw new SQLException("Erro ao listar administradores.", ex);
        }
        return administradores;
    }
}