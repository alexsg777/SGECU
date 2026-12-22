package prototipo.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import prototipo.model.SistemaModel;

public class NotificacionesView extends BaseContentView {

    private JLabel lblNoLeidas;
    private JLabel lblTotalAlertas;
    private JButton btnMarcarTodoLeido;
    private JButton btnLimpiarHistorial;

    private JTextField txtBuscarMensaje;
    private JComboBox<String> cmbFiltroEstado;

    private JTable tablaNotificaciones;
    private DefaultTableModel modeloTabla;

    private JLabel lblMensajeDetalle;
    private JLabel lblFechaDetalle;
    private JLabel lblEstadoDetalle;
    private JLabel lblEventoDetalle;

    public NotificacionesView(SistemaModel model) {
        super(
                "Notificaciones del Sistema",
                "Historial operativo y alertas automatizadas de inasistencias institucionales"
        );

        JPanel panelIzquierdo = UiFactory.section("Historial de Alertas");

        txtBuscarMensaje = UiFactory.textField("");
        cmbFiltroEstado = UiFactory.combo("Todas", "Leídas", "No Leídas");

        JPanel filterRow = UiFactory.formRow(
                UiFactory.fieldBlock("Buscar por palabra clave...", txtBuscarMensaje),
                UiFactory.fieldBlock("Filtrar por Estado", cmbFiltroEstado)
        );
        panelIzquierdo.add(filterRow, BorderLayout.NORTH);
        UiFactory.addGap(panelIzquierdo, 12);

        String[] columnas = {
            "Mensaje de Notificación", "Fecha Generación", "Estado", "Evento Asociado"
        };

        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        tablaNotificaciones = new JTable(modeloTabla);
        UiFactory.estilarTabla(tablaNotificaciones);

        tablaNotificaciones.setSelectionBackground(new Color(225, 240, 255));
        tablaNotificaciones.setSelectionForeground(new Color(15, 23, 42));

        tablaNotificaciones.getColumnModel().getColumn(2).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object val, boolean isSel, boolean hasF, int row, int col) {
                JLabel cell = (JLabel) super.getTableCellRendererComponent(table, val, isSel, hasF, row, col);
                cell.setHorizontalAlignment(SwingConstants.CENTER);
                cell.setFont(cell.getFont().deriveFont(Font.BOLD));

                if (val != null) {
                    String estado = val.toString().toUpperCase();
                    if (estado.contains("NO LEÍDA") || estado.contains("NO LEIDA")) {
                        cell.setForeground(new Color(220, 53, 69));
                    } else {
                        cell.setForeground(new Color(108, 117, 125));
                    }
                }
                return cell;
            }
        });

        panelIzquierdo.add(UiFactory.scroll(tablaNotificaciones), BorderLayout.CENTER);

        JPanel panelDerecho = new JPanel(new BorderLayout());
        panelDerecho.setOpaque(false);

        JPanel panelElementosVerticales = new JPanel();
        panelElementosVerticales.setOpaque(false);
        panelElementosVerticales.setLayout(new BoxLayout(panelElementosVerticales, BoxLayout.Y_AXIS));

        JPanel panelDetalle = UiFactory.section("Detalle de Notificación");
        panelDetalle.setLayout(new BoxLayout(panelDetalle, BoxLayout.Y_AXIS));
        panelDetalle.setAlignmentX(Component.LEFT_ALIGNMENT);

        lblFechaDetalle = new JLabel("-");
        lblEstadoDetalle = new JLabel("-");
        lblEventoDetalle = new JLabel("-");

        lblMensajeDetalle = new JLabel("<html>Seleccione una alerta para ver el mensaje completo...</html>");
        lblMensajeDetalle.setFont(new Font(UiTheme.FONT_FAMILY, Font.PLAIN, 15));
        lblMensajeDetalle.setForeground(new Color(40, 40, 40));
        lblMensajeDetalle.setAlignmentX(Component.LEFT_ALIGNMENT);

        Font labelTitleFont = new Font(UiTheme.FONT_FAMILY, Font.BOLD, 13);
        Font labelValueFont = new Font(UiTheme.FONT_FAMILY, Font.PLAIN, 15);
        Color labelTitleColor = new Color(70, 70, 70);
        Color labelValueColor = new Color(20, 20, 20);

        JLabel lblTitleMensaje = new JLabel("Mensaje:");
        lblTitleMensaje.setFont(labelTitleFont);
        lblTitleMensaje.setForeground(labelTitleColor);

        JLabel lblTitleFecha = new JLabel("Fecha:");
        lblTitleFecha.setFont(labelTitleFont);
        lblTitleFecha.setForeground(labelTitleColor);

        lblFechaDetalle.setFont(labelValueFont);
        lblFechaDetalle.setForeground(labelValueColor);

        JLabel lblTitleEstado = new JLabel("Estado:");
        lblTitleEstado.setFont(labelTitleFont);
        lblTitleEstado.setForeground(labelTitleColor);

        lblEstadoDetalle.setFont(labelValueFont);
        lblEstadoDetalle.setForeground(labelValueColor);

        JLabel lblTitleEvento = new JLabel("Evento Asociado:");
        lblTitleEvento.setFont(labelTitleFont);
        lblTitleEvento.setForeground(labelTitleColor);

        lblEventoDetalle.setFont(labelValueFont);
        lblEventoDetalle.setForeground(labelValueColor);

        panelDetalle.add(lblTitleMensaje);
        panelDetalle.add(lblMensajeDetalle);
        UiFactory.addGap(panelDetalle, 8);

        panelDetalle.add(lblTitleFecha);
        panelDetalle.add(lblFechaDetalle);
        UiFactory.addGap(panelDetalle, 8);

        panelDetalle.add(lblTitleEstado);
        panelDetalle.add(lblEstadoDetalle);
        UiFactory.addGap(panelDetalle, 8);

        panelDetalle.add(lblTitleEvento);
        panelDetalle.add(lblEventoDetalle);

        panelElementosVerticales.add(panelDetalle);
        UiFactory.addGap(panelElementosVerticales, 12);

        lblNoLeidas = new JLabel("0");
        lblTotalAlertas = new JLabel("0");

        JPanel gridContadores = new JPanel(new GridLayout(1, 2, 8, 0));
        gridContadores.setOpaque(false);
        gridContadores.setAlignmentX(Component.LEFT_ALIGNMENT);
        gridContadores.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));

        gridContadores.add(summary("No Leídas", lblNoLeidas, new Color(220, 53, 69)));
        gridContadores.add(summary("Total Alertas", lblTotalAlertas, new Color(13, 110, 253)));

        panelElementosVerticales.add(gridContadores);
        UiFactory.addGap(panelElementosVerticales, 12);

        btnMarcarTodoLeido = UiFactory.primaryButton("Marcar Todo como Leído");
        btnLimpiarHistorial = UiFactory.dangerButton("Vaciar Historial");

        btnMarcarTodoLeido.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnLimpiarHistorial.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnMarcarTodoLeido.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        btnLimpiarHistorial.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));

        panelElementosVerticales.add(btnMarcarTodoLeido);
        UiFactory.addGap(panelElementosVerticales, 8);
        panelElementosVerticales.add(btnLimpiarHistorial);

        panelDerecho.add(panelElementosVerticales, BorderLayout.NORTH);

        body().add(UiFactory.twoColumns(panelIzquierdo, panelDerecho, 0.65));

        tablaNotificaciones.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                int filaVista = tablaNotificaciones.getSelectedRow();
                if (filaVista != -1) {
                    int filaModelo = tablaNotificaciones.convertRowIndexToModel(filaVista);

                    String mensaje = modeloTabla.getValueAt(filaModelo, 0) != null ? modeloTabla.getValueAt(filaModelo, 0).toString() : "";
                    String fecha = modeloTabla.getValueAt(filaModelo, 1) != null ? modeloTabla.getValueAt(filaModelo, 1).toString() : "-";
                    String estado = modeloTabla.getValueAt(filaModelo, 2) != null ? modeloTabla.getValueAt(filaModelo, 2).toString() : "-";
                    String evento = modeloTabla.getValueAt(filaModelo, 3) != null ? modeloTabla.getValueAt(filaModelo, 3).toString() : "-";

                    actualizarDetalles(mensaje, fecha, estado, evento);
                }
            }
        });
    }

    public void actualizarDetalles(String mensaje, String fecha, String estado, String evento) {
        lblMensajeDetalle.setText("<html><body style='width: 230px; font-size: 14pt;'>" + mensaje + "</body></html>");
        lblFechaDetalle.setText(fecha);
        lblEstadoDetalle.setText(estado);
        lblEventoDetalle.setText(evento);
    }

    public void limpiarDetalles() {
        lblMensajeDetalle.setText("<html>Seleccione una alerta para ver el mensaje completo...</html>");
        lblFechaDetalle.setText("-");
        lblEstadoDetalle.setText("-");
        lblEventoDetalle.setText("-");
    }

    private JPanel summary(String label, JLabel lblValor, Color colorBorde) {
        JPanel card = UiFactory.card();
        card.setLayout(new BorderLayout(8, 0));

        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 4, 0, 0, colorBorde),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));

        lblValor.setFont(new Font(UiTheme.FONT_FAMILY, Font.BOLD, 26));
        lblValor.setForeground(colorBorde);
        lblValor.setHorizontalAlignment(SwingConstants.RIGHT);

        JLabel lblSub = UiFactory.subtitle(label);
        lblSub.setFont(new Font(UiTheme.FONT_FAMILY, Font.BOLD, 13));
        lblSub.setForeground(new Color(80, 80, 80));

        card.add(lblSub, BorderLayout.CENTER);
        card.add(lblValor, BorderLayout.EAST);

        return card;
    }

    public JLabel getLblNoLeidas() { return lblNoLeidas; }
    public JLabel getLblTotalAlertas() { return lblTotalAlertas; }
    public JButton getBtnMarcarTodoLeido() { return btnMarcarTodoLeido; }
    public JButton getBtnLimpiarHistorial() { return btnLimpiarHistorial; }
    public JTextField getTxtBuscarMensaje() { return txtBuscarMensaje; }
    public JComboBox<String> getCmbFiltroEstado() { return cmbFiltroEstado; }
    public JTable getTablaNotificaciones() { return tablaNotificaciones; }
    public DefaultTableModel getModeloTabla() { return modeloTabla; }
}