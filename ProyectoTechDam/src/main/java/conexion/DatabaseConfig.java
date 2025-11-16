package conexion;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DatabaseConfig {

    private static final String PROPS_FILE = "db.properties";

    public static Connection getConnection() throws SQLException {
        try (InputStream in = DatabaseConfig.class.getClassLoader().getResourceAsStream(PROPS_FILE)) {
            if (in == null) {
                throw new RuntimeException("No se encontró " + PROPS_FILE);
            }
            Properties props = new Properties();
            props.load(in);
            String url = props.getProperty("db.url");
            String user = props.getProperty("db.user");
            String password = props.getProperty("db.password");
            return DriverManager.getConnection(url, user, password);
        } catch (Exception e) {
            throw new SQLException("Error leyendo " + PROPS_FILE + " -> " + e.getMessage(), e);
        }
    }

    // utilitario para cerrar conexión (si no usas try-with-resources)
    public static void closeConnection(Connection conn) {
        if (conn != null) {
            try { conn.close(); } catch (SQLException ignored) {}
        }
    }
}
