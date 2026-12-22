package prototipo.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import prototipo.model.Evento;
import prototipo.model.SistemaModel;

public class EventosView extends BaseContentView {

    private final SistemaModel model;

    private JTable tabla;
    private DefaultTableModel modeloTabla;

    private JTextField txtBuscar;

    private JButton btnTodos;
    private JButton btnInternos;
    private JButton btnExternos;

    private JButton btnNuevo;
    private JButton btnEditar;
    private JButton btnEliminar;

    private JLabel lblDetalleNombre;
    private JLabel lblDetalleTipo;
    private JLabel lblDetalleLugar;
    private JLabel lblDetalleFechaHora;
    private JLabel lblDetalleParticipacion;
    private JLabel lblDetalleDescripcion;
    private JLabel lblDetalleGrupos;

    private JLabel lblTituloConvocatoria;
    private JLabel lblTituloGrupos;

    public EventosView(SistemaModel model) {
        super(
                "Eventos",
                "Gestión de eventos cívicos internos y externos"
        );

        this.model = model;
        
     

        JPanel filtros = new JPanel(new BorderLayout());
        filtros.setOpaque(false);

        JPanel izquierda = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        izquierda.setOpaque(false);

        btnTodos = UiFactory.primaryButton("Todos");
        btnInternos = UiFactory.secondaryButton("Internos");
        btnExternos = UiFactory.secondaryButton("Externos");

        // 1. Crear el Label estilizado para la barra de búsqueda
        JLabel lblBuscar = new JLabel("BUSCAR EVENTO...");
        lblBuscar.setFont(UiTheme.SMALL_BOLD);
        lblBuscar.setForeground(UiTheme.MUTED);

        // 2. Configurar el campo de texto
        txtBuscar = UiFactory.textField();
        txtBuscar.setPreferredSize(new Dimension(180, 32));

        // 3. Empacar el Label y el JTextField verticalmente
        JPanel panelBusqueda = new JPanel();
        panelBusqueda.setLayout(new BoxLayout(panelBusqueda, BoxLayout.Y_AXIS));
        panelBusqueda.setOpaque(false);

        lblBuscar.setAlignmentX(Component.LEFT_ALIGNMENT);
        txtBuscar.setAlignmentX(Component.LEFT_ALIGNMENT);

        panelBusqueda.add(lblBuscar);
        panelBusqueda.add(javax.swing.Box.createVerticalStrut(3)); // Espaciado entre texto y caja
        panelBusqueda.add(txtBuscar);

        // 4. Agregar los componentes al panel izquierdo
        izquierda.add(btnTodos);
        izquierda.add(btnInternos);
        izquierda.add(btnExternos);
        izquierda.add(javax.swing.Box.createHorizontalStrut(10));
        izquierda.add(panelBusqueda);

        filtros.add(izquierda, BorderLayout.WEST);

        btnNuevo = UiFactory.primaryButton("Nuevo Evento");
        UiFactory.setIconMas(btnNuevo);
        btnEditar = UiFactory.secondaryButton("Editar");
        btnEliminar = UiFactory.dangerButton("Eliminar");

        JPanel derecha = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        derecha.setOpaque(false);

        derecha.add(btnNuevo);
        derecha.add(btnEditar);
        derecha.add(btnEliminar);

        filtros.add(derecha, BorderLayout.EAST);

        UiFactory.fijarAltura(filtros);
        body().add(filtros);
        UiFactory.addGap(body(), 12);

        String[] columnas = {
            "ID", "Evento", "Tipo", "Fecha", "Hora", "Lugar", "Estado", "Convocatoria"
        };

        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabla = new JTable(modeloTabla);
        UiFactory.estilarTabla(tabla);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        configurarEstilosYRenderersTabla();

        JPanel seccionTabla = UiFactory.section("Eventos Registrados");
        seccionTabla.add(UiFactory.scroll(tabla), BorderLayout.CENTER);

        JPanel seccionDetalles = UiFactory.section("Información Expandida del Evento");
        JPanel panelContenedorDetalles = new JPanel();
        panelContenedorDetalles.setOpaque(false);
        panelContenedorDetalles.setLayout(new BoxLayout(panelContenedorDetalles, BoxLayout.Y_AXIS));

        lblDetalleNombre = new JLabel("Seleccione un evento de la lista");
        lblDetalleNombre.setFont(UiTheme.TITLE.deriveFont(Font.BOLD, 15f));
        lblDetalleNombre.setForeground(UiTheme.PRIMARY_DARK);

        lblDetalleTipo = new JLabel("-");
        lblDetalleLugar = new JLabel("-");
        lblDetalleFechaHora = new JLabel("-");
        lblDetalleParticipacion = new JLabel("-");
        lblDetalleDescripcion = new JLabel("<html><i>Sin descripción seleccionada.</i></html>");
        lblDetalleGrupos = new JLabel("<html><i>Ninguno asignado.</i></html>");

        panelContenedorDetalles.add(lblDetalleNombre);
        UiFactory.addGap(panelContenedorDetalles, 12);

        panelContenedorDetalles.add(crearBloqueInfo("Tipo de Acto:", lblDetalleTipo));
        panelContenedorDetalles.add(crearBloqueInfo("Fecha y Horario:", lblDetalleFechaHora));
        panelContenedorDetalles.add(crearBloqueInfo("Ubicación / Lugar:", lblDetalleLugar));

        lblTituloConvocatoria = new JLabel("<html><b>Modalidad:</b></html>");
        panelContenedorDetalles.add(crearBloqueInfoConTitulo(lblTituloConvocatoria, lblDetalleParticipacion));

        panelContenedorDetalles.add(crearBloqueInfo("Descripción extendida:", lblDetalleDescripcion));

        lblTituloGrupos = new JLabel("<html><b>Programas y Grupos Académicos Participantes:</b></html>");
        panelContenedorDetalles.add(crearBloqueInfoConTitulo(lblTituloGrupos, lblDetalleGrupos));

        JScrollPane scrollDetalles = UiFactory.scroll(panelContenedorDetalles);
        scrollDetalles.setBorder(null);
        scrollDetalles.setOpaque(false);
        scrollDetalles.getViewport().setOpaque(false);

        seccionDetalles.add(scrollDetalles, BorderLayout.CENTER);

        body().add(UiFactory.twoColumns(seccionTabla, seccionDetalles, 0.65));

        refrescarTabla();
    }

    private void configurarEstilosYRenderersTabla() {
        tabla.setRowHeight(36);
        tabla.setShowVerticalLines(false);
        tabla.setGridColor(new Color(230, 235, 240));

        Color colorSeleccionFondo = new Color(225, 240, 255);
        Color colorSeleccionTexto = new Color(15, 23, 42);

        tabla.setSelectionBackground(colorSeleccionFondo);
        tabla.setSelectionForeground(colorSeleccionTexto);

        tabla.getColumnModel().getColumn(0).setPreferredWidth(60);
        tabla.getColumnModel().getColumn(0).setMinWidth(55);
        tabla.getColumnModel().getColumn(1).setPreferredWidth(170);
        tabla.getColumnModel().getColumn(2).setPreferredWidth(85);
        tabla.getColumnModel().getColumn(3).setPreferredWidth(85);
        tabla.getColumnModel().getColumn(4).setPreferredWidth(60);
        tabla.getColumnModel().getColumn(5).setPreferredWidth(120);
        tabla.getColumnModel().getColumn(6).setPreferredWidth(125);
        tabla.getColumnModel().getColumn(7).setPreferredWidth(100);

        DefaultTableCellRenderer defaultRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {

                JLabel cell = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

                if (isSelected) {
                    cell.setBackground(colorSeleccionFondo);
                    cell.setForeground(colorSeleccionTexto);
                } else {
                    cell.setBackground(table.getBackground());
                    cell.setForeground(table.getForeground());
                }
                return cell;
            }
        };

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {

                JLabel cell = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                cell.setHorizontalAlignment(SwingConstants.CENTER);

                if (isSelected) {
                    cell.setBackground(colorSeleccionFondo);
                    cell.setForeground(colorSeleccionTexto);
                } else {
                    cell.setBackground(table.getBackground());
                    cell.setForeground(table.getForeground());
                }
                return cell;
            }
        };

        tabla.getColumnModel().getColumn(1).setCellRenderer(defaultRenderer);
        tabla.getColumnModel().getColumn(5).setCellRenderer(defaultRenderer);
        tabla.getColumnModel().getColumn(7).setCellRenderer(defaultRenderer);

        tabla.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        tabla.getColumnModel().getColumn(2).setCellRenderer(centerRenderer);
        tabla.getColumnModel().getColumn(3).setCellRenderer(centerRenderer);
        tabla.getColumnModel().getColumn(4).setCellRenderer(centerRenderer);

        tabla.getColumnModel().getColumn(6).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {

                JLabel label = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                label.setHorizontalAlignment(SwingConstants.CENTER);
                label.setFont(UiTheme.SMALL_BOLD);
                label.setOpaque(true);

                if (value != null) {
                    String estado = value.toString().toUpperCase();

                    if (estado.contains("PROGRAMADO")) {
                        label.setBackground(new Color(222, 235, 255));
                        label.setForeground(new Color(8, 66, 152));
                        label.setText("PROGRAMADO");

                    } else if (estado.contains("REALIZADO")) {
                        label.setBackground(new Color(219, 243, 227));
                        label.setForeground(new Color(15, 81, 50));
                        label.setText("REALIZADO");

                    } else if (estado.contains("CANCELADO")) {
                        label.setBackground(new Color(253, 226, 228));
                        label.setForeground(new Color(132, 32, 41));
                        label.setText("CANCELADO");
                    }
                }

                label.setBorder(BorderFactory.createEmptyBorder(2, 6, 2, 6));
                return label;
            }
        });

        tabla.getColumnModel().removeColumn(tabla.getColumnModel().getColumn(0));
    }

    private JPanel crearBloqueInfo(String titulo, JLabel lblValor) {
        JPanel bloque = new JPanel(new BorderLayout(5, 2));
        bloque.setOpaque(false);

        JLabel lblTitulo = new JLabel("<html><b>" + titulo + "</b></html>");
        lblTitulo.setFont(UiTheme.SMALL);
        lblTitulo.setForeground(UiTheme.MUTED);

        lblValor.setFont(UiTheme.BASE);
        lblValor.setForeground(UiTheme.TEXT);

        bloque.add(lblTitulo, BorderLayout.NORTH);
        bloque.add(lblValor, BorderLayout.CENTER);

        JPanel contenedor = new JPanel(new BorderLayout());
        contenedor.setOpaque(false);
        contenedor.add(bloque, BorderLayout.CENTER);
        contenedor.add(javax.swing.Box.createVerticalStrut(10), BorderLayout.SOUTH);

        return contenedor;
    }

    public void refrescarTabla() {
        modeloTabla.setRowCount(0);
        for (Evento ev : model.eventos()) {
            modeloTabla.addRow(new Object[]{
                ev.idEvento(),
                ev.nombreEvento(),
                ev.nombreTipoEvento(),
                ev.fecha(),
                ev.hora(),
                ev.nombreLugar(),
                ev.nombreEstadoEvento(),
                ev.nombreConvocatoria()
            });
        }
    }

    public void refrescarTablaFiltrada(List<Evento> listaFiltrada) {
        modeloTabla.setRowCount(0);
        for (Evento ev : listaFiltrada) {
            modeloTabla.addRow(new Object[]{
                ev.idEvento(),
                ev.nombreEvento(),
                ev.nombreTipoEvento(),
                ev.fecha(),
                ev.hora(),
                ev.nombreLugar(),
                ev.nombreEstadoEvento(),
                ev.nombreConvocatoria()
            });
        }
    }

    private JPanel crearBloqueInfoConTitulo(JLabel lblTitulo, JLabel lblValor) {
        JPanel bloque = new JPanel(new BorderLayout(5, 2));
        bloque.setOpaque(false);

        lblTitulo.setFont(UiTheme.SMALL);
        lblTitulo.setForeground(UiTheme.MUTED);

        lblValor.setFont(UiTheme.BASE);
        lblValor.setForeground(UiTheme.TEXT);

        bloque.add(lblTitulo, BorderLayout.NORTH);
        bloque.add(lblValor, BorderLayout.CENTER);

        JPanel contenedor = new JPanel(new BorderLayout());
        contenedor.setOpaque(false);
        contenedor.add(bloque, BorderLayout.CENTER);
        contenedor.add(javax.swing.Box.createVerticalStrut(10), BorderLayout.SOUTH);

        return contenedor;
    }

    public void mostrarDetalleEvento(Evento ev) {
        if (ev == null) {
            lblDetalleNombre.setText("Seleccione un evento de la lista");
            lblDetalleTipo.setText("-");
            lblDetalleFechaHora.setText("-");
            lblDetalleLugar.setText("-");
            lblDetalleParticipacion.setText("-");
            lblDetalleDescripcion.setText("<html><i>Sin descripción seleccionada.</i></html>");
            lblDetalleGrupos.setText("<html><i>Ninguno asignado.</i></html>");
            lblTituloGrupos.setText("<html><b>Programas y Grupos Académicos Participantes:</b></html>");
            return;
        }

        lblDetalleNombre.setText(ev.nombreEvento());
        lblDetalleTipo.setText(ev.nombreTipoEvento() + " (" + ev.nombreEstadoEvento() + ")");
        lblDetalleFechaHora.setText(ev.fecha() + " a las " + ev.hora() + " hrs");
        lblDetalleLugar.setText(ev.nombreLugar());

        String modalidad = (ev.nombreConvocatoria() != null) ? ev.nombreConvocatoria().replace("_", " ") : "-";
        lblDetalleParticipacion.setText(modalidad);

        boolean estaCancelado = "CANCELADO".equalsIgnoreCase(ev.nombreEstadoEvento());
        String desc = (ev.descripcion() != null && !ev.descripcion().isBlank()) ? ev.descripcion() : "Sin descripción adicional.";

        lblDetalleDescripcion.setText(estaCancelado
                ? "<html><span style='color:#D32F2F;'>" + desc + "</span></html>"
                : "<html>" + desc + "</html>");

        boolean esInterno = "INTERNO".equalsIgnoreCase(ev.nombreTipoEvento());
        if (esInterno) {
            lblTituloGrupos.setText("<html><b>Programa Educativo / Grupos Responsables:</b></html>");
        } else {
            lblTituloGrupos.setText("<html><b>Programas y Grupos Académicos Participantes:</b></html>");
        }

        if (ev.gruposParticipantes() == null || ev.gruposParticipantes().isBlank()) {
            lblDetalleGrupos.setText("N/A (Participación General)");
        } else {
            lblDetalleGrupos.setText("<html>" + ev.gruposParticipantes() + "</html>");
        }
    }

    public JTextField getTxtBuscar() {
        return txtBuscar;
    }

    public JTable getTabla() {
        return tabla;
    }

    public DefaultTableModel getModeloTabla() {
        return modeloTabla;
    }

    public JButton getBtnTodos() {
        return btnTodos;
    }

    public JButton getBtnInternos() {
        return btnInternos;
    }

    public JButton getBtnExternos() {
        return btnExternos;
    }

    public JButton getBtnNuevo() {
        return btnNuevo;
    }

    public JButton getBtnEditar() {
        return btnEditar;
    }

    public JButton getBtnEliminar() {
        return btnEliminar;
    }

    public JLabel getLblDetalleNombre() {
        return lblDetalleNombre;
    }

    public JLabel getLblDetalleTipo() {
        return lblDetalleTipo;
    }

    public JLabel getLblDetalleLugar() {
        return lblDetalleLugar;
    }

    public JLabel getLblDetalleFechaHora() {
        return lblDetalleFechaHora;
    }

    public JLabel getLblDetalleParticipacion() {
        return lblDetalleParticipacion;
    }

    public JLabel getLblDetalleDescripcion() {
        return lblDetalleDescripcion;
    }

    public JLabel getLblDetalleGrupos() {
        return lblDetalleGrupos;
    }
}
