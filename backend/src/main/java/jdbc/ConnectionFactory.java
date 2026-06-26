package jdbc;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;

public abstract class ConnectionFactory {

    private static ConnectionFactory instance = null;

    protected static final String PROPERTIES_PATH = "datasource.properties";

    protected ConnectionFactory() {
    }

    public static ConnectionFactory getInstance() {
        if (instance == null) {
            try {
                Properties properties = new Properties();
                InputStream input = ConnectionFactory.class.getClassLoader().getResourceAsStream(PROPERTIES_PATH);

                if (input == null) {
                    throw new IOException("Arquivo '" + PROPERTIES_PATH + "' não encontrado no classpath. Verifique se ele está em 'src/main/resources'.");
                }

                properties.load(input);
                String dbServer = properties.getProperty("server");

                if ("postgresql".equalsIgnoreCase(dbServer)) {
                    instance = new PgConnectionFactory();
                } else {
                    throw new RuntimeException("Servidor de banco de dados não suportado: " + dbServer);
                }
            } catch (IOException e) {
                throw new DataAccessException("Erro crítico ao ler o arquivo de configuração do banco de dados.", e);
            }
        }
        return instance;
    }

    public abstract Connection getConnection() throws SQLException;
}