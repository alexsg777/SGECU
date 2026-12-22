package prototipo.controller;

import java.awt.Desktop;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.filechooser.FileNameExtensionFilter;
import prototipo.view.ManualUsuarioView;

public class ManualUsuarioController {

    private final ManualUsuarioView view;

    private static final String RUTA_MANUAL_PDF = "/prototipo/view/manual_usuario.pdf";

    public ManualUsuarioController(ManualUsuarioView view) {
        this.view = view;
        inicializarEventos();
    }

    private void inicializarEventos() {
        view.getBtnDescargarPdf().addActionListener(e -> descargarManualPdf());
    }

    private void descargarManualPdf() {
        URL recurso = getClass().getResource(RUTA_MANUAL_PDF);
        if (recurso == null) {
            JOptionPane.showMessageDialog(
                    view.component(),
                    "No se encontró el archivo del manual dentro del sistema.",
                    "Manual de Usuario",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        JFileChooser selector = new JFileChooser();
        selector.setDialogTitle("Guardar Manual de Usuario");
        selector.setSelectedFile(new File("Manual_de_Usuario_SGECU.pdf"));
        selector.setFileFilter(new FileNameExtensionFilter("Archivos PDF (*.pdf)", "pdf"));

        int seleccion = selector.showSaveDialog(view.component());
        if (seleccion != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File destino = selector.getSelectedFile();
        if (!destino.getName().toLowerCase().endsWith(".pdf")) {
            destino = new File(destino.getAbsolutePath() + ".pdf");
        }

        try (InputStream entrada = recurso.openStream()) {
            Files.copy(entrada, destino.toPath(), StandardCopyOption.REPLACE_EXISTING);

            int abrir = JOptionPane.showConfirmDialog(
                    view.component(),
                    "El manual se guardó correctamente en:\n" + destino.getAbsolutePath()
                            + "\n\n¿Desea abrirlo ahora?",
                    "Descarga Completa",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.INFORMATION_MESSAGE
            );

            if (abrir == JOptionPane.YES_OPTION) {
                abrirArchivo(destino);
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(
                    view.component(),
                    "Ocurrió un error al guardar el manual: " + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void abrirArchivo(File archivo) {
        try {
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(archivo);
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(
                    view.component(),
                    "El archivo se guardó, pero no se pudo abrir automáticamente:\n" + ex.getMessage(),
                    "Aviso",
                    JOptionPane.WARNING_MESSAGE
            );
        }
    }
}
