package es.parque.bd;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import com.zaxxer.hikari.pool.HikariPool;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Pool de conexiones MySQL (HikariCP) compartido por toda la aplicación. */
public class Database {

    private static final Logger LOG = LoggerFactory.getLogger(Database.class);

    private static final String ARCHIVO_CONFIGURACION = "db.properties";
    private static final String NOMBRE_POOL = "ParqueAtracciones-Pool";

    private static final String CLAVE_URL = "db.url";
    private static final String CLAVE_USUARIO = "db.username";
    private static final String CLAVE_PASSWORD = "db.password";

    private static final String ENV_URL = "DB_URL";
    private static final String ENV_USUARIO = "DB_USERNAME";
    private static final String ENV_PASSWORD = "DB_PASSWORD";

    private static Database instancia;
    private HikariDataSource dataSource;

    private Database() {
    }

    public static Database getInstancia() {
        if (instancia == null) {
            instancia = new Database();
        }
        return instancia;
    }

    /**
     * El pool se crea en la primera petición (y no en el constructor) para que la
     * aplicación arranque aunque MySQL no esté disponible y se pueda usar ObjectDB.
     */
    public Connection getConnection() throws SQLException {
        if (dataSource == null) {
            dataSource = crearPool(cargarConfiguracion());
        }
        return dataSource.getConnection();
    }

    public void cerrarPool() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
            LOG.info("Pool de conexiones cerrado correctamente.");
        }
    }

    private Properties cargarConfiguracion() throws SQLException {
        Properties props = new Properties();

        try (InputStream input = getClass().getClassLoader().getResourceAsStream(ARCHIVO_CONFIGURACION)) {
            if (input != null) {
                props.load(input);
            }
        } catch (IOException e) {
            throw new SQLException("Error al leer " + ARCHIVO_CONFIGURACION, e);
        }

        sobrescribirConEntorno(props, CLAVE_URL, ENV_URL);
        sobrescribirConEntorno(props, CLAVE_USUARIO, ENV_USUARIO);
        sobrescribirConEntorno(props, CLAVE_PASSWORD, ENV_PASSWORD);

        if (props.getProperty(CLAVE_URL) == null) {
            throw new SQLException("Falta la configuración de MySQL: crea " + ARCHIVO_CONFIGURACION
                + " a partir de db.properties.example o define la variable " + ENV_URL + ".");
        }
        return props;
    }

    private static void sobrescribirConEntorno(Properties props, String clave, String variable) {
        String valor = System.getenv(variable);
        if (valor != null && !valor.isBlank()) {
            props.setProperty(clave, valor);
        }
    }

    private HikariDataSource crearPool(Properties props) throws SQLException {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(props.getProperty(CLAVE_URL));
        config.setUsername(props.getProperty(CLAVE_USUARIO));
        config.setPassword(props.getProperty(CLAVE_PASSWORD));
        config.setMaximumPoolSize(Integer.parseInt(props.getProperty("hikari.maximumPoolSize", "5")));
        config.setConnectionTimeout(Long.parseLong(props.getProperty("hikari.connectionTimeout", "30000")));
        config.setIdleTimeout(Long.parseLong(props.getProperty("hikari.idleTimeout", "600000")));
        config.setPoolName(NOMBRE_POOL);

        try {
            return new HikariDataSource(config);
        } catch (HikariPool.PoolInitializationException e) {
            throw new SQLException("No se pudo conectar a MySQL: " + e.getMessage(), e);
        }
    }
}
