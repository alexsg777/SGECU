package prototipo.controller;

import java.awt.Desktop;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.SwingWorker;
import javax.swing.filechooser.FileNameExtensionFilter;
import prototipo.database.ConfiguracionBD;
import prototipo.view.RespaldoView;

public class RespaldoController {

    private static final String MYSQLDUMP = "mysqldump";
    private static final String MYSQL = "mysql";

    private final RespaldoView view;

    private final String dbName;
    private final String dbUser;
    private final String dbPass;
    private final String folderPath;

    public RespaldoController(RespaldoView view) {
        this.view = view;
        this.dbName = ConfiguracionBD.nombreBaseDatos();
        this.dbUser = ConfiguracionBD.usuario();
        this.dbPass = ConfiguracionBD.contrasena();
        this.folderPath = ConfiguracionBD.directorioRespaldos();

        inicializarDatos();
        inicializarEventos();
    }

    private void inicializarDatos() {
        view.setNombreBaseDatos(dbName);
        view.setRutaRespaldos(folderPath);

        File carpeta = new File(folderPath);
        if (!carpeta.exists()) {
            carpeta.mkdirs();
        }

        actualizarEtiquetaUltimoRespaldo();
    }

    private void actualizarEtiquetaUltimoRespaldo() {
        File carpeta = new File(folderPath);
        if (carpeta.exists() && carpeta.isDirectory()) {
            File[] archivos = carpeta.listFiles((dir, name) -> name.toLowerCase().endsWith(".sql"));
            if (archivos != null && archivos.length > 0) {
                Arrays.sort(archivos, Comparator.comparingLong(File::lastModified).reversed());
                File ultimoArchivo = archivos[0];
                String horaVisual = new SimpleDateFormat("dd/MM/yyyy HH:mm").format(new Date(ultimoArchivo.lastModified()));
                view.setUltimoRespaldo(ultimoArchivo.getName() + " (" + horaVisual + ")");
                return;
            }
        }
        view.setUltimoRespaldo("Sin respaldos generados");
    }

    private void inicializarEventos() {
        view.getBtnCrearRespaldo().addActionListener(e -> crearCopiaSeguridad());
        view.getBtnRestaurarRespaldo().addActionListener(e -> restaurarCopiaSeguridad());
        view.getBtnAbrirCarpeta().addActionListener(e -> abrirCarpetaEnWindows());
        view.getBtnEliminarRespaldo().addActionListener(e -> eliminarArchivoRespaldo());
    }

    private void crearCopiaSeguridad() {
        String timestamp = new SimpleDateFormat("yyyyMMdd_HHmm").format(new Date());
        String fileName = dbName + "_" + timestamp + ".sql";
        File destino = new File(folderPath, fileName);

        List<String> argumentos = List.of(dbName, "-r", destino.getAbsolutePath());
        ejecutarHerramienta(
                MYSQLDUMP,
                argumentos,
                null,
                "Copia de seguridad '" + fileName + "' creada con éxito.",
                () -> view.setUltimoRespaldo(fileName + " (" +
                        new SimpleDateFormat("dd/MM/yyyy HH:mm").format(new Date()) + ")")
        );
    }

    private void restaurarCopiaSeguridad() {
        JFileChooser chooser = new JFileChooser(folderPath);
        chooser.setDialogTitle("Seleccione el archivo de respaldo para restaurar");
        chooser.setFileFilter(new FileNameExtensionFilter("Archivos de respaldo (*.sql)", "sql"));

        int seleccion = chooser.showOpenDialog(view.component());
        if (seleccion != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File archivo = chooser.getSelectedFile();

        int confirmacion = JOptionPane.showConfirmDialog(
                view.component(),
                "¿Está seguro de restaurar el archivo '" + archivo.getName() + "'?\n"
                        + "¡ATENCIÓN! Esta acción reemplazará de forma total los datos actuales del sistema.",
                "Confirmar Restauración Crítica",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (confirmacion != JOptionPane.YES_OPTION) {
            return;
        }

        ejecutarHerramienta(
                MYSQL,
                List.of(dbName),
                archivo,
                "Base de datos restaurada con éxito. El sistema está sincronizado.",
                this::actualizarEtiquetaUltimoRespaldo
        );
    }

    /**
     * Ejecuta mysqldump/mysql fuera del EDT. La contraseña se entrega mediante
     * un archivo de opciones temporal para que no quede visible en la línea de comandos.
     */
    private void ejecutarHerramienta(String herramienta, List<String> argumentos, File entrada,
                                     String mensajeExito, Runnable alFinalizar) {
        setAccionesHabilitadas(false);

        SwingWorker<Boolean, Void> worker = new SwingWorker<>() {
            @Override
            protected Boolean doInBackground() {
                Path archivoOpciones = crearArchivoOpciones();
                if (archivoOpciones == null) {
                    return false;
                }

                try {
                    List<String> comando = new ArrayList<>();
                    comando.add(herramienta);
                    comando.add("--defaults-extra-file=" + archivoOpciones.toAbsolutePath());
                    comando.addAll(argumentos);

                    ProcessBuilder constructor = new ProcessBuilder(comando);
                    if (entrada != null) {
                        constructor.redirectInput(entrada);
                    }
                    constructor.redirectErrorStream(true);

                    Process proceso = constructor.start();
                    String salida = new String(proceso.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
                    int resultado = proceso.waitFor();

                    if (resultado != 0) {
                        System.err.println("Error de " + herramienta + ": " + salida.trim());
                    }
                    return resultado == 0;
                } catch (Exception ex) {
                    System.err.println("Excepción al ejecutar " + herramienta + ": " + ex.getMessage());
                    return false;
                } finally {
                    try {
                        Files.deleteIfExists(archivoOpciones);
                    } catch (IOException ex) {
                        System.err.println("No se pudo borrar el archivo temporal de opciones: " + ex.getMessage());
                    }
                }
            }

            @Override
            protected void done() {
                setAccionesHabilitadas(true);
                try {
                    if (Boolean.TRUE.equals(get())) {
                        alFinalizar.run();
                        JOptionPane.showMessageDialog(
                                view.component(),
                                mensajeExito,
                                "Éxito",
                                JOptionPane.INFORMATION_MESSAGE
                        );
                    } else {
                        JOptionPane.showMessageDialog(
                                view.component(),
                                "No se pudo completar la operación. Verifique que '" + herramienta
                                        + "' esté en el PATH y que la configuración de la base de datos sea correcta.",
                                "Error",
                                JOptionPane.ERROR_MESSAGE
                        );
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(
                            view.component(),
                            "Error inesperado: " + ex.getMessage(),
                            "Error",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        };

        worker.execute();
    }

    private Path crearArchivoOpciones() {
        try {
            Path archivo = Files.createTempFile("sgecu-mysql-", ".cnf");
            List<String> lineas = List.of(
                    "[client]",
                    "user=" + dbUser,
                    "password=" + dbPass
            );
            Files.write(archivo, lineas, StandardCharsets.UTF_8);
            return archivo;
        } catch (IOException ex) {
            System.err.println("No se pudo crear el archivo de opciones: " + ex.getMessage());
            return null;
        }
    }

    private void setAccionesHabilitadas(boolean habilitadas) {
        view.getBtnCrearRespaldo().setEnabled(habilitadas);
        view.getBtnRestaurarRespaldo().setEnabled(habilitadas);
        view.getBtnEliminarRespaldo().setEnabled(habilitadas);
    }

    private void abrirCarpetaEnWindows() {
        try {
            File carpeta = new File(folderPath);
            if (carpeta.exists()) {
                Desktop.getDesktop().open(carpeta);
            } else {
                JOptionPane.showMessageDialog(
                        view.component(),
                        "La carpeta de respaldos aún no existe.",
                        "Aviso",
                        JOptionPane.WARNING_MESSAGE
                );
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(
                    view.component(),
                    "No se pudo abrir el explorador de archivos: " + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void eliminarArchivoRespaldo() {
        JFileChooser chooser = new JFileChooser(folderPath);
        chooser.setDialogTitle("Seleccione el archivo de respaldo que desea eliminar");
        chooser.setFileFilter(new FileNameExtensionFilter("Archivos SQL (*.sql)", "sql"));

        int seleccion = chooser.showOpenDialog(view.component());
        if (seleccion != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File archivo = chooser.getSelectedFile();

        int confirmacion = JOptionPane.showConfirmDialog(
                view.component(),
                "¿Desea eliminar permanentemente el archivo '" + archivo.getName() + "' del disco duro?",
                "Confirmar Eliminación",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.ERROR_MESSAGE
        );

        if (confirmacion != JOptionPane.YES_OPTION) {
            return;
        }

        if (archivo.delete()) {
            JOptionPane.showMessageDialog(view.component(), "Archivo eliminado del almacenamiento.");
            actualizarEtiquetaUltimoRespaldo();
        } else {
            JOptionPane.showMessageDialog(
                    view.component(),
                    "No se pudo eliminar el archivo. Verifique que no esté abierto por otro programa.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
