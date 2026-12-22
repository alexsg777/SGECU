package prototipo;

import java.sql.Connection;
import java.util.concurrent.CountDownLatch;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import prototipo.controller.AppController;
import prototipo.database.Conexion;
import prototipo.model.SistemaModel;
import prototipo.util.TareasSegundoPlano;
import prototipo.view.UiTheme;

public class Main {

    public static void main(String[] args) {
        // SwingWorker usa hilos daemon: sin este bloqueo la JVM puede terminar
        // antes de que se muestre la ventana de acceso mientras se valida la BD.
        CountDownLatch inicializacion = new CountDownLatch(1);

        SwingUtilities.invokeLater(() -> {
            configureLookAndFeel();

            // La validación de conexión y la carga inicial no deben bloquear la interfaz.
            TareasSegundoPlano.ejecutar(
                    () -> {
                        try (Connection conexion = Conexion.conectar()) {
                            if (!conexion.isValid(2)) {
                                throw new IllegalStateException("La conexión con la base de datos no es válida.");
                            }
                        }
                        return new SistemaModel();
                    },
                    modelo -> {
                        new AppController(modelo).start();
                        inicializacion.countDown();
                    },
                    error -> {
                        error.printStackTrace();
                        JOptionPane.showMessageDialog(
                                null,
                                "No se pudo iniciar el sistema. Verifique la conexión y la configuración de la base de datos.",
                                "Error de inicio",
                                JOptionPane.ERROR_MESSAGE
                        );
                        inicializacion.countDown();
                        System.exit(1);
                    }
            );
        });

        try {
            inicializacion.await();
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        }
    }

    private static void configureLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }

        configurarEstilosGlobales();
    }

    private static void configurarEstilosGlobales() {
        java.awt.Font fuenteGlobal = UiTheme.BASE;
        for (Object key : UIManager.getLookAndFeelDefaults().keySet()) {
            if (String.valueOf(key).toLowerCase().endsWith(".font")) {
                UIManager.put(key, fuenteGlobal);
            }
        }

        UIManager.put("TableHeader.font", UiTheme.MEDIUM_BOLD);
        UIManager.put("TableHeader.background", UiTheme.TABLE_HEADER_BG);
        UIManager.put("TableHeader.foreground", UiTheme.TABLE_HEADER_FG);
        UIManager.put("TableHeader.opaque", Boolean.FALSE);

        UIManager.put("Table.font", UiTheme.BASE);
        UIManager.put("Table.foreground", UiTheme.TEXT);
        UIManager.put("Table.rowHeight", 38);
        UIManager.put("Table.gridColor", UiTheme.TABLE_GRID);
        UIManager.put("Table.selectionBackground", UiTheme.TABLE_SELECTED_BG);
        UIManager.put("Table.selectionForeground", UiTheme.TABLE_SELECTED_FG);
    }
}