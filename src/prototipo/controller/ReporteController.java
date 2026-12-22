package prototipo.controller;

import java.awt.Component;
import java.awt.Desktop;
import java.awt.Dimension;
import java.awt.HeadlessException;
import java.awt.Toolkit;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import prototipo.dao.ReporteDAO;
import prototipo.model.Evento;
import prototipo.model.Reporte;
import prototipo.model.Usuario;
import prototipo.util.GeneradorPDF1;
import prototipo.util.SesionUsuario;
import prototipo.util.TareasSegundoPlano;
import prototipo.view.ReportesView;

public class ReporteController {

    private final ReportesView view;
    private final ReporteDAO reporteDAO;

    private String tipoReporteActual = "TODOS";
    private long solicitudFiltrosActual;

    public ReporteController(ReportesView view) {
        this.view = view;
        this.reporteDAO = new ReporteDAO();

        initController();
    }

    private void initController() {
        view.agregarListenerFiltros(e -> aplicarFiltroSuperior());

        view.getBtnTodos().addActionListener(e -> seleccionarTipoReporte("TODOS"));
        view.getBtnInternos().addActionListener(e -> seleccionarTipoReporte("INTERNO"));
        view.getBtnExternos().addActionListener(e -> seleccionarTipoReporte("EXTERNO"));

        view.getBtnLimpiar().addActionListener(e -> limpiarFiltrosYMostrarTodo());

        view.getBtnGenerarReporte().addActionListener(e -> generarReportePDF());

        view.getBtnAbrirPDF().addActionListener(e -> abrirPDFSeleccionado());
        view.getBtnImprimirHistorial().addActionListener(e -> imprimirHistorial());

        view.marcarTipoSeleccionado("TODOS", nombreLegibleTipoReporte("TODOS"));
        aplicarFiltrosCombinados();
        actualizarTablaHistorial();
    }

    private void seleccionarTipoReporte(String tipoFiltro) {
        tipoReporteActual = tipoFiltro;
        view.marcarTipoSeleccionado(tipoFiltro, nombreLegibleTipoReporte(tipoFiltro));
        aplicarFiltrosCombinados();
    }

    private void aplicarFiltrosCombinados() {
        String fechaInicio = view.getFechaDesdeISO();
        String fechaFin = view.getFechaHastaISO();
        String tipo = tipoReporteActual;
        long solicitud = ++solicitudFiltrosActual;

        TareasSegundoPlano.ejecutar(
                () -> {
                    List<Evento> eventos = reporteDAO.obtenerEventosParaReporte(
                            tipo, "TODOS", fechaInicio, fechaFin
                    );
                    return eventos != null ? eventos : new ArrayList<Evento>();
                },
                eventos -> {
                    if (solicitud == solicitudFiltrosActual) {
                        view.refrescarVistaPrevia(eventos);
                    }
                },
                error -> {
                    error.printStackTrace();
                    JOptionPane.showMessageDialog(
                            view,
                            "No se pudo aplicar el filtro de eventos.",
                            "Error",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
        );
    }

    public void aplicarFiltroSuperior() {
        aplicarFiltrosCombinados();
    }

    private void limpiarFiltrosYMostrarTodo() {
        view.limpiarFiltros();
        seleccionarTipoReporte("TODOS");
    }

    private record InstantaneaTabla(List<String> columnas, List<List<Object>> filas) {
    }

    private void generarReportePDF() {
        DefaultTableModel modeloVistaPrevia = view.getModeloVistaPrevia();
        if (modeloVistaPrevia.getRowCount() == 0) {
            mostrarMensajeCentro(
                    "No hay eventos incluidos en la vista previa para generar el reporte.",
                    "Sin Datos",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        String tipoReporte = nombreLegibleTipoReporte(tipoReporteActual);
        String tipoFiltro = tipoReporteActual;
        String nombreSugerido = "Reporte_Eventos_" + System.currentTimeMillis() + ".pdf";

        JFileChooser fileChooser = new JFileChooserCentrado();
        fileChooser.setDialogTitle("Guardar Reporte PDF");
        fileChooser.setSelectedFile(new File(nombreSugerido));
        fileChooser.setFileFilter(new FileNameExtensionFilter("Archivos PDF (*.pdf)", "pdf"));

        int userSelection = fileChooser.showSaveDialog(view);
        if (userSelection != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File archivoUsuario = fileChooser.getSelectedFile();
        String rutaDestinoUsuario = archivoUsuario.getAbsolutePath();
        if (!rutaDestinoUsuario.toLowerCase().endsWith(".pdf")) {
            rutaDestinoUsuario += ".pdf";
        }
        File archivoFinal = new File(rutaDestinoUsuario);
        String rutaPdfUsuario = rutaDestinoUsuario;

        String rutaCarpetaInterna = "reportes_pdf";
        File folderInterno = new File(rutaCarpetaInterna);
        if (!folderInterno.exists()) {
            folderInterno.mkdirs();
        }

        String rutaCompletaInterna = rutaCarpetaInterna + File.separator + archivoFinal.getName();
        File archivoInterno = new File(rutaCompletaInterna);

        // La tabla Swing se lee aquí, en el EDT; el trabajador solo recibe datos.
        InstantaneaTabla instantanea = capturarVistaPrevia(modeloVistaPrevia);
        String usuario = nombreUsuarioSesion();
        int idUsuario = idUsuarioSesion();
        int idTipoReporte = obtenerIdTipoReporte(tipoFiltro);

        view.getBtnGenerarReporte().setEnabled(false);

        TareasSegundoPlano.ejecutar(
                () -> {
                    boolean ok = GeneradorPDF1.exportarTablaPDF(
                            instantanea.columnas(),
                            instantanea.filas(),
                            "Reporte General de Eventos (" + tipoReporte + ")",
                            rutaPdfUsuario,
                            usuario
                    );
                    if (!ok) {
                        throw new IllegalStateException("Error al escribir el archivo PDF en disco.");
                    }

                    Files.copy(archivoFinal.toPath(), archivoInterno.toPath(), StandardCopyOption.REPLACE_EXISTING);

                    String fechaHoraGeneracion = LocalDateTime.now()
                            .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

                    Reporte nuevoReporte = new Reporte(
                            0,
                            archivoFinal.getName(),
                            tipoReporte,
                            fechaHoraGeneracion,
                            rutaCompletaInterna,
                            "",
                            idUsuario,
                            usuario
                    );

                    if (!reporteDAO.insertar(nuevoReporte, idTipoReporte)) {
                        System.err.println("El reporte se generó pero no se pudo registrar en el historial.");
                    }
                    return rutaPdfUsuario;
                },
                ruta -> {
                    view.getBtnGenerarReporte().setEnabled(true);
                    actualizarTablaHistorial();
                    mostrarMensajeCentro(
                            "Reporte generado y guardado exitosamente en:\n" + ruta,
                            "Reporte Generado",
                            JOptionPane.INFORMATION_MESSAGE
                    );
                },
                error -> {
                    view.getBtnGenerarReporte().setEnabled(true);
                    error.printStackTrace();
                    mostrarMensajeCentro(
                            "Error al generar el reporte PDF: " + error.getMessage(),
                            "Error",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
        );
    }

    private InstantaneaTabla capturarVistaPrevia(DefaultTableModel modelo) {
        List<String> columnas = new ArrayList<>();
        for (int i = 0; i < modelo.getColumnCount(); i++) {
            columnas.add(modelo.getColumnName(i));
        }

        List<List<Object>> filas = new ArrayList<>();
        for (int fila = 0; fila < modelo.getRowCount(); fila++) {
            List<Object> valores = new ArrayList<>();
            for (int col = 0; col < modelo.getColumnCount(); col++) {
                valores.add(modelo.getValueAt(fila, col));
            }
            filas.add(valores);
        }

        return new InstantaneaTabla(columnas, filas);
    }

    private Usuario usuarioSesion() {
        return SesionUsuario.getUsuario();
    }

    private String nombreUsuarioSesion() {
        Usuario usuario = usuarioSesion();
        return usuario != null ? usuario.nombreUsuario() : "Administrador";
    }

    private int idUsuarioSesion() {
        Usuario usuario = usuarioSesion();
        return usuario != null ? usuario.idUsuario() : 1;
    }

    private String nombreLegibleTipoReporte(String tipoFiltro) {
        if ("INTERNO".equalsIgnoreCase(tipoFiltro)) {
            return "Eventos Internos";
        } else if ("EXTERNO".equalsIgnoreCase(tipoFiltro)) {
            return "Eventos Externos";
        }
        return "Todos los Eventos";
    }

    private int obtenerIdTipoReporte(String tipoFiltro) {
        if ("INTERNO".equalsIgnoreCase(tipoFiltro)) {
            return 2;
        } else if ("EXTERNO".equalsIgnoreCase(tipoFiltro)) {
            return 3;
        }
        return 1;
    }

    private void actualizarTablaHistorial() {
        TareasSegundoPlano.ejecutar(
                reporteDAO::listarHistorial,
                listaHistorial -> {
                    view.getModeloHistorial().setRowCount(0);
                    if (listaHistorial != null) {
                        for (Reporte r : listaHistorial) {
                            view.getModeloHistorial().addRow(new Object[]{
                                r.idReporte(),
                                r.nombreReporte(),
                                r.tipoReporte(),
                                r.fechaGeneracion(),
                                r.archivoPdf(),
                                r.nombreUsuario()
                            });
                        }
                    }
                },
                error -> {
                    error.printStackTrace();
                    JOptionPane.showMessageDialog(
                            view,
                            "No se pudo cargar el historial de reportes.",
                            "Error",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
        );
    }

    private void abrirPDFSeleccionado() {
        int fila = view.getTablaHistorial().getSelectedRow();
        if (fila == -1) {
            mostrarMensajeCentro("Seleccione un reporte del historial.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String rutaPdf = String.valueOf(view.getModeloHistorial().getValueAt(fila, 4));
        try {
            File archivo = new File(rutaPdf);
            if (archivo.exists()) {
                Desktop.getDesktop().open(archivo);
            } else {
                mostrarMensajeCentro("El archivo PDF no se encuentra en el disco: " + rutaPdf, "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            mostrarMensajeCentro("No se pudo abrir el archivo PDF: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void imprimirHistorial() {
        try {
            boolean completado = view.getTablaHistorial().print();
            if (completado) {
                mostrarMensajeCentro("Impresión completada.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (Exception ex) {
            mostrarMensajeCentro("Error al imprimir: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void mostrarMensajeCentro(String mensaje, String titulo, int tipoMensaje) {
        JOptionPane pane = new JOptionPane(mensaje, tipoMensaje);
        JDialog dialog = pane.createDialog(null, titulo);
        
        dialog.pack();
        Dimension tamPantalla = Toolkit.getDefaultToolkit().getScreenSize();
        int x = (tamPantalla.width - dialog.getWidth()) / 2;
        int y = (tamPantalla.height - dialog.getHeight()) / 2;
        dialog.setLocation(x, y);
        
        dialog.setVisible(true);
    }

    
    private static class JFileChooserCentrado extends JFileChooser {
        @Override
        protected JDialog createDialog(Component parent) throws HeadlessException {
            JDialog dialog = super.createDialog(parent);
            dialog.pack();
            Dimension tamPantalla = Toolkit.getDefaultToolkit().getScreenSize();
            int x = (tamPantalla.width - dialog.getWidth()) / 2;
            int y = (tamPantalla.height - dialog.getHeight()) / 2;
            dialog.setLocation(x, y);
            return dialog;
        }
    }
}