package jdbc;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;


public class PgConnectionFactory extends ConnectionFactory {
    private final String dbUrl;
    private final String dbUser;
    private final String dbPassword;

    public PgConnectionFactory() {
        try {
            Class.forName("org.postgresql.Driver");

            Properties properties = new Properties();
            InputStream input = getClass().getClassLoader().getResourceAsStream(PROPERTIES_PATH);

            if (input == null) {
                throw new IOException("Arquivo 'datasource.properties' não encontrado no classpath.");
            }

            properties.load(input);

            String dbHost = properties.getProperty("host");
            String dbPort = properties.getProperty("port");
            String dbName = properties.getProperty("name");

            this.dbUrl = "jdbc:postgresql://" + dbHost + ":" + dbPort + "/" + dbName;
            this.dbUser = properties.getProperty("user");
            this.dbPassword = properties.getProperty("password");

        } catch (IOException | ClassNotFoundException e) {
            throw new DataAccessException("Falha ao inicializar a fábrica de conexão PostgreSQL.", e);
        }
    }


    @Override
    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(dbUrl, dbUser, dbPassword);
    }
}