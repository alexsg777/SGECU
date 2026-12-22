package prototipo.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import prototipo.model.Evento;
import prototipo.model.Notificacion;
import prototipo.model.SistemaModel;

public class DashboardView extends BaseContentView {

    private JLabel lblTotalEventos;
    private JLabel lblEventosInternos;
    private JLabel lblEventosExternos;
    private JLabel lblAlertasUrgentes;

    private JTable tablaProximos;
    private DefaultTableModel modeloTabla;
    private JPanel panelListaNotificaciones;

    private JButton btnAccesoNuevoEvento;
    private JButton btnAccesoVerAlertas;

    public DashboardView(SistemaModel model) {
        super(
                "Panel Principal",
                "Resumen general del Sistema de Gestión de Eventos Universitarios"
        );

        JPanel barraAccesos = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        barraAccesos.setOpaque(false);

        btnAccesoNuevoEvento = UiFactory.primaryButton("Agendar Nuevo Acto");
        UiFactory.setIconMas(btnAccesoNuevoEvento);
        btnAccesoVerAlertas = UiFactory.secondaryButton("» Ver Todo el Historial");

        JLabel lblAcceso = new JLabel("Accesos Rápidos: ");
        lblAcceso.setFont(UiTheme.SMALL_BOLD);
        lblAcceso.setForeground(UiTheme.MUTED);

        barraAccesos.add(lblAcceso);
        barraAccesos.add(btnAccesoNuevoEvento);
        barraAccesos.add(btnAccesoVerAlertas);
        UiFactory.fijarAltura(barraAccesos);
        body().add(barraAccesos);
        UiFactory.addGap(body(), 8);

        lblTotalEventos = new JLabel("0");
        lblEventosInternos = new JLabel("0");
        lblEventosExternos = new JLabel("0");
        lblAlertasUrgentes = new JLabel("0");

        JPanel stats = new JPanel(new GridLayout(1, 4, 12, 0));
        stats.setOpaque(false);

        stats.add(statCard("Eventos Totales", lblTotalEventos, "Registrados en agenda", UiTheme.PRIMARY, "/prototipo/view/icon_agenda.png"));
        stats.add(statCard("Actos Internos", lblEventosInternos, "Ceremonias de la U.", new Color(25, 135, 84), "/prototipo/view/icon_internos.png"));
        stats.add(statCard("Actos Externos", lblEventosExternos, "Convocatorias fuera", new Color(13, 110, 253), "/prototipo/view/icon_externos.png"));
        stats.add(statCard("Alertas Pendientes", lblAlertasUrgentes, "Acciones requeridas", new Color(220, 53, 69), "/prototipo/view/icon_alerta.png"));

        UiFactory.fijarAltura(stats);
        body().add(stats);
        UiFactory.addGap(body(), 16);

        JPanel panelEventos = UiFactory.section("Próximos eventos en Agenda");

        String[] columnas = {"Nombre del Evento", "Fecha", "Horario", "Clasificación", "Estado"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tablaProximos = new JTable(modeloTabla);
        UiFactory.estilarTabla(tablaProximos);

        Color azulSeleccion = new Color(220, 235, 252);
        Color textoSeleccion = new Color(15, 23, 42);

        tablaProximos.setSelectionBackground(azulSeleccion);
        tablaProximos.setSelectionForeground(textoSeleccion);

        DefaultTableCellRenderer renderizadorBase = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object val, boolean isSel, boolean hasF, int row, int col) {
                Component c = super.getTableCellRendererComponent(table, val, isSel, hasF, row, col);
                if (isSel) {
                    c.setBackground(azulSeleccion);
                    c.setForeground(textoSeleccion);
                } else {
                    c.setBackground(table.getBackground());
                    c.setForeground(UiTheme.TEXT);
                }
                return c;
            }
        };
        tablaProximos.setDefaultRenderer(Object.class, renderizadorBase);

        tablaProximos.setAutoResizeMode(JTable.AUTO_RESIZE_SUBSEQUENT_COLUMNS);
        tablaProximos.getColumnModel().getColumn(0).setPreferredWidth(200);
        tablaProximos.getColumnModel().getColumn(0).setMinWidth(150);
        tablaProximos.getColumnModel().getColumn(1).setPreferredWidth(85);
        tablaProximos.getColumnModel().getColumn(2).setPreferredWidth(65);
        tablaProximos.getColumnModel().getColumn(3).setPreferredWidth(90);
        tablaProximos.getColumnModel().getColumn(4).setPreferredWidth(100);

        tablaProximos.getColumnModel().getColumn(4).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object val, boolean isSel, boolean hasF, int row, int col) {
                JLabel cell = (JLabel) super.getTableCellRendererComponent(table, val, isSel, hasF, row, col);
                cell.setHorizontalAlignment(SwingConstants.CENTER);
                cell.setFont(UiTheme.SMALL_BOLD);

                if (isSel) {
                    cell.setBackground(azulSeleccion);
                } else {
                    cell.setBackground(table.getBackground());
                }

                if (val != null) {
                    String estado = val.toString().toUpperCase();
                    if (estado.contains("CANCELADO")) {
                        cell.setForeground(new Color(220, 53, 69));
                    } else if (estado.contains("PROGRAMADO")) {
                        cell.setForeground(new Color(13, 110, 253));
                    } else if (estado.contains("REALIZADO")) {
                        cell.setForeground(new Color(25, 135, 84));
                    } else if (!isSel) {
                        cell.setForeground(UiTheme.TEXT);
                    }
                }
                return cell;
            }
        });

        JScrollPane scrollTabla = UiFactory.scroll(tablaProximos);
        scrollTabla.setMinimumSize(new Dimension(480, 250));
        panelEventos.add(scrollTabla, BorderLayout.CENTER);

        JPanel panelNotificaciones = UiFactory.section("Alertas e Inasistencias Recientes");

        panelListaNotificaciones = new JPanel();
        panelListaNotificaciones.setOpaque(false);
        panelListaNotificaciones.setLayout(new BoxLayout(panelListaNotificaciones, BoxLayout.Y_AXIS));

        JScrollPane scrollNotificaciones = UiFactory.scroll(panelListaNotificaciones);
        scrollNotificaciones.setBorder(BorderFactory.createEmptyBorder());

        scrollNotificaciones.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        scrollNotificaciones.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        scrollNotificaciones.setMinimumSize(new Dimension(320, 250));
        scrollNotificaciones.setPreferredSize(new Dimension(360, 250));

        panelNotificaciones.add(scrollNotificaciones, BorderLayout.CENTER);

        JPanel contenedorDosColumnas = UiFactory.twoColumns(panelEventos, panelNotificaciones, 0.62);
        body().add(contenedorDosColumnas);

        actualizarDashboard(model.eventos(), model.notificaciones());
    }

    public void actualizarDashboard(List<Evento> listaEventos, List<Notificacion> listaNotificaciones) {
        long total = listaEventos.size();
        long internos = listaEventos.stream()
                .filter(e -> e.nombreTipoEvento() != null && e.nombreTipoEvento().equalsIgnoreCase("INTERNO"))
                .count();
        long externos = listaEventos.stream()
                .filter(e -> e.nombreTipoEvento() != null && e.nombreTipoEvento().equalsIgnoreCase("EXTERNO"))
                .count();

        long alertasNoLeidas = listaNotificaciones.stream().filter(n -> !n.leida()).count();

        lblTotalEventos.setText(String.valueOf(total));
        lblEventosInternos.setText(String.valueOf(internos));
        lblEventosExternos.setText(String.valueOf(externos));
        lblAlertasUrgentes.setText(String.valueOf(alertasNoLeidas));

        java.time.LocalDate hoy = java.time.LocalDate.now();

        modeloTabla.setRowCount(0);
        listaEventos.stream()
                .filter(e -> e.fecha() != null && !e.fecha().isBefore(hoy))
                .sorted((e1, e2) -> {
                    int comparacionFecha = e1.fecha().compareTo(e2.fecha());
                    if (comparacionFecha != 0) {
                        return comparacionFecha;
                    }
                    if (e1.hora() != null && e2.hora() != null) {
                        return e1.hora().compareTo(e2.hora());
                    }
                    return 0;
                })
                .limit(5)
                .forEach(e -> modeloTabla.addRow(new Object[]{
            e.nombreEvento(),
            e.fecha() != null ? e.fecha().toString() : "",
            e.hora(),
            e.nombreTipoEvento(),
            e.nombreEstadoEvento()
        }));

        panelListaNotificaciones.removeAll();

        List<Notificacion> noLeidasTop = listaNotificaciones.stream()
                .filter(n -> !n.leida())
                .limit(5)
                .toList();

        if (noLeidasTop.isEmpty()) {
            JLabel lblVacio = new JLabel("<html><i>✓ No hay alertas pendientes de revisión.</i></html>");
            lblVacio.setFont(UiTheme.BASE);
            lblVacio.setForeground(new Color(25, 135, 84));
            lblVacio.setBorder(BorderFactory.createEmptyBorder(12, 12, 0, 0));
            panelListaNotificaciones.add(lblVacio);
        } else {
            noLeidasTop.forEach(n -> {
                JPanel fila = UiFactory.card();
                fila.setLayout(new BorderLayout(8, 0));

                fila.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 4, 0, 0, new Color(220, 53, 69)),
                        BorderFactory.createEmptyBorder(8, 10, 8, 10)
                ));

                JTextArea txtMensaje = new JTextArea(n.mensaje());
                txtMensaje.setFont(UiTheme.SMALL);
                txtMensaje.setForeground(UiTheme.TEXT);
                txtMensaje.setLineWrap(true);
                txtMensaje.setWrapStyleWord(true);
                txtMensaje.setEditable(false);
                txtMensaje.setFocusable(false);
                txtMensaje.setOpaque(false);
                txtMensaje.setBorder(null);

                fila.add(txtMensaje, BorderLayout.CENTER);

                String fechaBadge = "Reciente";
                if (n.fechaGeneracion() != null) {
                    String f = n.fechaGeneracion().toString();
                    fechaBadge = f.length() >= 10 ? f.substring(0, 10) : f;
                }

                JPanel panelBadge = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
                panelBadge.setOpaque(false);
                panelBadge.add(UiFactory.badge(fechaBadge));

                fila.add(panelBadge, BorderLayout.EAST);

                panelListaNotificaciones.add(fila);
                panelListaNotificaciones.add(javax.swing.Box.createVerticalStrut(8));
            });
        }

        panelListaNotificaciones.revalidate();
        panelListaNotificaciones.repaint();
    }

    private JPanel statCard(String titulo, JLabel numero, String nota, Color colorIndicador, String rutaIcono) {
        JPanel card = UiFactory.card();
        card.setLayout(new BorderLayout(0, 10));

        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(3, 0, 0, 0, colorIndicador),
                UiTheme.padded(12, 14, 12, 14)
        ));

        javax.swing.ImageIcon icono = UiFactory.icon(rutaIcono, 34, colorIndicador);
        if (icono != null) {
            JLabel lblIcono = new JLabel(icono);

            UiFactory.RoundedPanel fondoIcono = new UiFactory.RoundedPanel(new GridBagLayout(), 12);
            fondoIcono.setOpaque(false);
            fondoIcono.setBackground(new Color(
                    colorIndicador.getRed(),
                    colorIndicador.getGreen(),
                    colorIndicador.getBlue(),
                    35
            ));
            fondoIcono.setPreferredSize(new java.awt.Dimension(56, 56));
            fondoIcono.add(lblIcono);

            JPanel wrapIcono = new JPanel(new GridBagLayout());
            wrapIcono.setOpaque(false);
            wrapIcono.add(fondoIcono);

            card.add(wrapIcono, BorderLayout.EAST);
        }

        JPanel stack = new JPanel();
        stack.setOpaque(false);
        stack.setLayout(new BoxLayout(stack, BoxLayout.Y_AXIS));

        JLabel lblTitulo = UiFactory.sectionTitle(titulo);
        lblTitulo.setFont(UiTheme.SMALL_BOLD);
        stack.add(lblTitulo);

        stack.add(javax.swing.Box.createVerticalStrut(4));

        numero.setFont(UiTheme.TITLE.deriveFont(Font.BOLD, 26f));
        numero.setForeground(UiTheme.TEXT);
        stack.add(numero);

        stack.add(javax.swing.Box.createVerticalStrut(2));
        stack.add(UiFactory.subtitle(nota));

        card.add(stack, BorderLayout.CENTER);

        return card;
    }

    public JButton getBtnAccesoNuevoEvento() {
        return btnAccesoNuevoEvento;
    }

    public JButton getBtnAccesoVerAlertas() {
        return btnAccesoVerAlertas;
    }
}