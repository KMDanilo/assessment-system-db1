package dao;

import java.sql.SQLException;
import java.util.Optional;
import model.Usuario;

public interface UsuarioDAO extends DAO<Usuario> {

    /**
     * Autentica um usuário com base no email e senha.
     * Se bem-sucedido, preenche o objeto Usuario com os dados do banco (ID, Nome).
     * @param usuario Objeto contendo o email e a senha para autenticar.
     * @throws SQLException para erros de banco.
     * @throws SecurityException se as credenciais estiverem incorretas.
     */
    public void authenticate(Usuario usuario) throws SQLException, SecurityException;

    /**
     * Busca um usuário pelo seu endereço de e-mail.
     * @param email O e-mail a ser buscado.
     * @return um Optional contendo o usuário se encontrado.
     * @throws SQLException para erros de banco.
     */
    public Optional<Usuario> findByEmail(String email) throws SQLException;
}