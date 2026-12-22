package prototipo.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;

public class ManualUsuarioView implements ContentView {

    private final JPanel root;
    private final JButton btnDescargarPdf;

    public ManualUsuarioView() {
        root = new JPanel(new BorderLayout(0, 15));
        root.setOpaque(false);
        root.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);

        JLabel title = UiFactory.title(title());
        JLabel subTitle = UiFactory.subtitle(subtitle());

        JPanel titleBox = new JPanel();
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));
        titleBox.setOpaque(false);
        titleBox.add(title);
        titleBox.add(Box.createVerticalStrut(4));
        titleBox.add(subTitle);

        btnDescargarPdf = UiFactory.primaryButton("Descargar Manual (PDF)");
        javax.swing.ImageIcon iconoDescarga = UiFactory.icon("/prototipo/view/icon_descargar_manual.png", 20, Color.WHITE);
        if (iconoDescarga != null) {
            btnDescargarPdf.setIcon(iconoDescarga);
            btnDescargarPdf.setIconTextGap(8);
        }

        headerPanel.add(titleBox, BorderLayout.WEST);
        headerPanel.add(btnDescargarPdf, BorderLayout.EAST);
        root.add(headerPanel, BorderLayout.NORTH);

        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setOpaque(false);

        contentPanel.add(crearSeccionManual(
            "1. Gestión de Eventos y Programas",
            "Permite dar de alta, modificar y organizar actos cívicos. Puedes programar las fechas de los eventos, asignar los discursos, orden del día y seleccionar las instituciones educativas u organizadoras participantes."
        ));
        contentPanel.add(Box.createVerticalStrut(15));

        contentPanel.add(crearSeccionManual(
            "2. Calendario de Eventos",
            "Muestra una vista cronológica completa de todas las actividades agendadas. Facilita la identificación visual de eventos próximos para evitar empalmes de horarios e imprevistos."
        ));
        contentPanel.add(Box.createVerticalStrut(15));

        contentPanel.add(crearSeccionManual(
            "3. Módulo de Reportes",
            "Genera e imprime reportes oficiales e historiales de eventos finalizados o pendientes. Los reportes pueden ser exportados o filtrados por rangos de fechas e instituciones."
        ));
        contentPanel.add(Box.createVerticalStrut(15));

        contentPanel.add(crearSeccionManual(
            "4. Respaldos y Seguridad",
            "Ofrece la posibilidad de generar copias de seguridad (Backups) de la base de datos MySQL local para resguardar la información ante cualquier fallo técnico."
        ));
        contentPanel.add(Box.createVerticalStrut(15));

        contentPanel.add(crearSeccionManual(
            "5. Gestión de Usuarios y Permisos",
            "Permite administrar las cuentas con acceso al sistema, asignando roles y credenciales para garantizar el uso seguro de las funciones administrativas."
        ));

        root.add(contentPanel, BorderLayout.CENTER);
    }

    private JPanel crearSeccionManual(String titulo, String descripcion) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            UiTheme.roundedBorder(UiTheme.BORDER, UiTheme.RADIUS, 1, 1, 1, 1),
            BorderFactory.createEmptyBorder(15, 18, 15, 18)
        ));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));

        JLabel lblTitulo = new JLabel(titulo);
        lblTitulo.setFont(UiTheme.TITLE.deriveFont(Font.BOLD, 15f));
        lblTitulo.setForeground(UiTheme.TEXT_PRIMARY);

        JLabel lblDesc = new JLabel("<html><body style='width: 750px;'>" + descripcion + "</body></html>");
        lblDesc.setFont(UiTheme.BASE);
        lblDesc.setForeground(UiTheme.TEXT_SECONDARY);

        card.add(lblTitulo);
        card.add(Box.createVerticalStrut(6));
        card.add(lblDesc);

        return card;
    }

    public JButton getBtnDescargarPdf() {
        return btnDescargarPdf;
    }

    @Override
    public String title() {
        return "Manual de Usuario y Guía del Sistema";
    }

    @Override
    public String subtitle() {
        return "Consulta las instrucciones de uso de cada módulo del sistema.";
    }

    @Override
    public JComponent component() {
        return root;
    }
}