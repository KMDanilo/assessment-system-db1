package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;
import model.Usuario;

public class PgUsuarioDAO implements UsuarioDAO {

    private final Connection connection;


    private static final String AUTHENTICATE_QUERY = "SELECT ID_Usuario, Nome FROM USUARIO WHERE Email = ? AND Senha = md5(?);";
    private static final String CREATE_QUERY = "INSERT INTO USUARIO(Nome, Email, Senha) VALUES(?, ?, md5(?)) RETURNING ID_Usuario;";
    private static final String READ_QUERY = "SELECT Nome, Email FROM USUARIO WHERE ID_Usuario = ?;";
    private static final String FIND_BY_EMAIL_QUERY = "SELECT ID_Usuario, Nome FROM USUARIO WHERE Email = ?;";
    private static final String ALL_QUERY = "SELECT ID_Usuario, Nome, Email FROM USUARIO ORDER BY Nome;";
    private static final String UPDATE_QUERY = "UPDATE USUARIO SET Nome = ?, Email = ? WHERE ID_Usuario = ?;";
    private static final String DELETE_QUERY = "DELETE FROM USUARIO WHERE ID_Usuario = ?;";

    public PgUsuarioDAO(Connection connection) {
        this.connection = connection;
    }

    @Override
    public void authenticate(Usuario usuario) throws SQLException, SecurityException {
        try (PreparedStatement statement = connection.prepareStatement(AUTHENTICATE_QUERY)) {
            statement.setString(1, usuario.getEmail());
            statement.setString(2, usuario.getSenha());

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    usuario.setIdUsuario(result.getLong("ID_Usuario"));
                    usuario.setNome(result.getString("Nome"));
                    usuario.setSenha(null);
                } else {
                    throw new SecurityException("E-mail ou senha incorretos.");
                }
            }
        } catch (SQLException ex) {
            Logger.getLogger(PgUsuarioDAO.class.getName()).log(Level.SEVERE, "DAO", ex);
            throw new SQLException("Erro ao autenticar usuário.", ex);
        }
    }

    @Override
    public Usuario create(Usuario usuario) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(CREATE_QUERY, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, usuario.getNome());
            statement.setString(2, usuario.getEmail());
            statement.setString(3, usuario.getSenha());

            int affectedRows = statement.executeUpdate();

            if (affectedRows == 0) {
                throw new SQLException("Erro ao inserir usuário, nenhuma linha afetada.");
            }

            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    usuario.setIdUsuario(generatedKeys.getLong(1));
                    usuario.setSenha(null);
                } else {
                    throw new SQLException("Erro ao inserir usuário, não foi possível obter o ID.");
                }
            }
            return usuario;

        } catch (SQLException ex) {
            Logger.getLogger(PgUsuarioDAO.class.getName()).log(Level.SEVERE, "DAO", ex);
            if ("23505".equals(ex.getSQLState())) {
                throw new SQLException("Erro ao inserir usuário: o e-mail informado já existe.", ex);
            }
            throw new SQLException("Erro ao inserir usuário.", ex);
        }
    }

    @Override
    public Optional<Usuario> read(Long id) throws SQLException {
        Usuario usuario = null;
        try (PreparedStatement statement = connection.prepareStatement(READ_QUERY)) {
            statement.setLong(1, id);
            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    usuario = new Usuario();
                    usuario.setIdUsuario(id);
                    usuario.setNome(result.getString("Nome"));
                    usuario.setEmail(result.getString("Email"));
                }
            }
        } catch (SQLException ex) {
            Logger.getLogger(PgUsuarioDAO.class.getName()).log(Level.SEVERE, "DAO", ex);
            throw new SQLException("Erro ao visualizar usuário.", ex);
        }
        return Optional.ofNullable(usuario);
    }

    @Override
    public Optional<Usuario> findByEmail(String email) throws SQLException {
        Usuario usuario = null;
        try (PreparedStatement statement = connection.prepareStatement(FIND_BY_EMAIL_QUERY)) {
            statement.setString(1, email);
            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    usuario = new Usuario();
                    usuario.setIdUsuario(result.getLong("ID_Usuario"));
                    usuario.setNome(result.getString("Nome"));
                    usuario.setEmail(email);
                }
            }
        } catch (SQLException ex) {
            Logger.getLogger(PgUsuarioDAO.class.getName()).log(Level.SEVERE, "DAO", ex);
            throw new SQLException("Erro ao buscar usuário por e-mail.", ex);
        }
        return Optional.ofNullable(usuario);
    }

    @Override
    public void update(Usuario usuario) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(UPDATE_QUERY)) {
            statement.setString(1, usuario.getNome());
            statement.setString(2, usuario.getEmail());
            statement.setLong(3, usuario.getIdUsuario());

            if (statement.executeUpdate() < 1) {
                throw new SQLException("Erro ao editar: usuário não encontrado.");
            }
        } catch (SQLException ex) {
            Logger.getLogger(PgUsuarioDAO.class.getName()).log(Level.SEVERE, "DAO", ex);
            if ("23505".equals(ex.getSQLState())) {
                throw new SQLException("Erro ao editar usuário: o e-mail informado já existe.", ex);
            }
            throw new SQLException("Erro ao editar usuário.", ex);
        }
    }

    @Override
    public void delete(Long id) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(DELETE_QUERY)) {
            statement.setLong(1, id);
            if (statement.executeUpdate() < 1) {
                throw new SQLException("Erro ao excluir: usuário não encontrado.");
            }
        } catch (SQLException ex) {
            Logger.getLogger(PgUsuarioDAO.class.getName()).log(Level.SEVERE, "DAO", ex);
            throw new SQLException("Erro ao excluir usuário.", ex);
        }
    }

    @Override
    public List<Usuario> all() throws SQLException {
        List<Usuario> userList = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement(ALL_QUERY);
             ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                Usuario usuario = new Usuario();
                usuario.setIdUsuario(result.getLong("ID_Usuario"));
                usuario.setNome(result.getString("Nome"));
                usuario.setEmail(result.getString("Email"));
                userList.add(usuario);
            }
        } catch (SQLException ex) {
            Logger.getLogger(PgUsuarioDAO.class.getName()).log(Level.SEVERE, "DAO", ex);
            throw new SQLException("Erro ao listar usuários.", ex);
        }
        return userList;
    }
}