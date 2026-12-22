package prototipo.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Fábrica de conexiones a la base de datos del sistema.
 *
 * <p>Los datos de acceso no están escritos en el código: se leen desde
 * {@link ConfiguracionBD} (propiedades del sistema, variables de entorno o
 * {@code config/application.properties}).</p>
 */
public final class Conexion {

    private Conexion() {
    }

    public static Connection conectar() throws SQLException {
        return DriverManager.getConnection(
                ConfiguracionBD.url(),
                ConfiguracionBD.usuario(),
                ConfiguracionBD.contrasena()
        );
    }
}
