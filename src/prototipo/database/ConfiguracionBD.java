package prototipo.database;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * Centraliza la configuración de la base de datos y de los respaldos.
 *
 * <p>Orden de prioridad para cada valor:</p>
 * <ol>
 *     <li>Propiedad del sistema (por ejemplo {@code -Dsgecu.db.url=...}).</li>
 *     <li>Variable de entorno (por ejemplo {@code SGECU_DB_URL}).</li>
 *     <li>Archivo {@code config/application.properties} (classpath o directorio de trabajo).</li>
 *     <li>Valor por defecto seguro, sin credenciales reales.</li>
 * </ol>
 */
public final class ConfiguracionBD {

    public static final String PREFIJO_PROPIEDAD = "sgecu.";

    private static final String ARCHIVO_CONFIGURACION = "config/application.properties";
    private static final Properties PROPIEDADES = cargarPropiedades();

    private ConfiguracionBD() {
    }

    public static String url() {
        return valor("sgecu.db.url", "SGECU_DB_URL", "jdbc:mysql://localhost:3306/sgecu");
    }

    public static String usuario() {
        return valor("sgecu.db.user", "SGECU_DB_USER", "root");
    }

    public static String contrasena() {
        return valor("sgecu.db.password", "SGECU_DB_PASSWORD", "");
    }

    public static String nombreBaseDatos() {
        return valor("sgecu.db.name", "SGECU_DB_NAME", "sgecu");
    }

    public static String directorioRespaldos() {
        String directorioPorDefecto = "C:" + File.separator + "SGECU" + File.separator + "Respaldos";
        return valor("sgecu.respaldos.dir", "SGECU_RESPALDOS_DIR", directorioPorDefecto);
    }

    private static String valor(String clave, String variableEntorno, String defecto) {
        String valor = System.getProperty(clave);
        if (esValido(valor)) {
            return valor.trim();
        }

        valor = System.getenv(variableEntorno);
        if (esValido(valor)) {
            return valor.trim();
        }

        valor = PROPIEDADES.getProperty(clave);
        if (esValido(valor)) {
            return valor.trim();
        }

        return defecto;
    }

    private static boolean esValido(String valor) {
        return valor != null && !valor.isBlank();
    }

    private static Properties cargarPropiedades() {
        Properties propiedades = new Properties();

        try (InputStream entrada = Thread.currentThread()
                .getContextClassLoader().getResourceAsStream(ARCHIVO_CONFIGURACION)) {
            if (entrada != null) {
                propiedades.load(entrada);
                return propiedades;
            }
        } catch (IOException ex) {
            System.err.println("No se pudo leer " + ARCHIVO_CONFIGURACION + ": " + ex.getMessage());
        }

        Path rutaExterna = Path.of(ARCHIVO_CONFIGURACION);
        if (Files.isRegularFile(rutaExterna)) {
            try (InputStream entrada = Files.newInputStream(rutaExterna)) {
                propiedades.load(entrada);
            } catch (IOException ex) {
                System.err.println("No se pudo leer " + rutaExterna + ": " + ex.getMessage());
            }
        }

        return propiedades;
    }
}
