package prototipo.view;

import com.github.lgooddatepicker.components.DatePicker;
import com.github.lgooddatepicker.components.DatePickerSettings;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridLayout;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import prototipo.model.Evento;

public class ReportesView extends BaseContentView {

    private DatePicker dpFechaDesde;
    private DatePicker dpFechaHasta;

    private JTable tablaVistaPrevia;
    private DefaultTableModel modeloVistaPrevia;

    private JTable tablaHistorial;
    private DefaultTableModel modeloHistorial;

    private JButton btnGenerarReporte;
    private JButton btnLimpiar;
    private JButton btnAbrirPDF;
    private JButton btnImprimirHistorial;

    private JButton btnTodos;
    private JButton btnInternos;
    private JButton btnExternos;

    private JLabel lblFiltroActivo;

    private JPanel cardTodos;
    private JPanel cardInternos;
    private JPanel cardExternos;

    public ReportesView() {
        super(
                "Reportes",
                "Generación de reportes de eventos universitarios"
        );

        JPanel filtros = UiFactory.section("Filtros");

        dpFechaDesde = crearDatePicker();
        dpFechaHasta = crearDatePicker();

        dpFechaDesde.setDate(LocalDate.now().withDayOfYear(1));
        dpFechaHasta.setDate(LocalDate.now());

        filtros.add(
                UiFactory.formRow(
                        UiFactory.fieldBlock("Fecha desde", dpFechaDesde),
                        UiFactory.fieldBlock("Fecha hasta", dpFechaHasta)
                ),
                BorderLayout.CENTER
        );

        btnGenerarReporte = UiFactory.primaryButton("Generar reporte");
        javax.swing.ImageIcon iconoGenerar = UiFactory.icon("/prototipo/view/icon_download.png", 20, Color.WHITE);
        if (iconoGenerar != null) {
            btnGenerarReporte.setIcon(iconoGenerar);
            btnGenerarReporte.setIconTextGap(8);
        }
        btnLimpiar = UiFactory.secondaryButton("Limpiar");

        filtros.add(UiFactory.buttonBar(btnGenerarReporte, btnLimpiar), BorderLayout.SOUTH);
        body().add(filtros);
        UiFactory.addGap(body(), 12);

        JPanel reportes = new JPanel(new GridLayout(1, 3, 12, 12));
        reportes.setOpaque(false);

        btnTodos = UiFactory.primaryButton("Ver Todos");
        btnInternos = UiFactory.primaryButton("Ver Internos");
        btnExternos = UiFactory.primaryButton("Ver Externos");

        cardTodos = reportCard("Todos los Eventos", "Muestra todos los eventos registrados en el sistema.", btnTodos);
        cardInternos = reportCard("Eventos Internos", "Muestra únicamente ceremonias y eventos internos.", btnInternos);
        cardExternos = reportCard("Eventos Externos", "Muestra únicamente eventos externos.", btnExternos);

        reportes.add(cardTodos);
        reportes.add(cardInternos);
        reportes.add(cardExternos);

        body().add(reportes);
        UiFactory.addGap(body(), 12);

        JPanel vistaPrevia = UiFactory.section(null);

        JPanel encabezadoVistaPrevia = new JPanel(new BorderLayout());
        encabezadoVistaPrevia.setOpaque(false);
        encabezadoVistaPrevia.add(UiFactory.sectionTitle("Eventos incluidos en el reporte"), BorderLayout.WEST);

        lblFiltroActivo = new JLabel("Mostrando: Todos los Eventos");
        lblFiltroActivo.setFont(UiTheme.SMALL);
        lblFiltroActivo.setForeground(UiTheme.MUTED);
        encabezadoVistaPrevia.add(lblFiltroActivo, BorderLayout.EAST);

        vistaPrevia.add(encabezadoVistaPrevia, BorderLayout.NORTH);

        String[] columnasVistaPrevia = {
            "No.",
            "Fecha",
            "Evento / Conmemoración",
            "Participantes / Programa",
            "Hora",
            "Lugar",
            "Estado"
        };

        modeloVistaPrevia = new DefaultTableModel(columnasVistaPrevia, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        tablaVistaPrevia = new JTable(modeloVistaPrevia);
        UiFactory.estilarTabla(tablaVistaPrevia);

        tablaVistaPrevia.setSelectionBackground(new Color(225, 240, 255));
        tablaVistaPrevia.setSelectionForeground(new Color(15, 23, 42));

        tablaVistaPrevia.getColumnModel().removeColumn(tablaVistaPrevia.getColumnModel().getColumn(0));

        vistaPrevia.add(UiFactory.scroll(tablaVistaPrevia), BorderLayout.CENTER);
        body().add(vistaPrevia);
        UiFactory.addGap(body(), 12);

        JPanel vista = UiFactory.section("Historial de Reportes Generados");

        String[] columnasHistorial = {"ID", "Nombre del Reporte", "Tipo", "Fecha Generación", "Archivo PDF", "Usuario"};

        modeloHistorial = new DefaultTableModel(columnasHistorial, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        tablaHistorial = new JTable(modeloHistorial);
        UiFactory.estilarTabla(tablaHistorial);

        tablaHistorial.setSelectionBackground(new Color(225, 240, 255));
        tablaHistorial.setSelectionForeground(new Color(15, 23, 42));

        tablaHistorial.getColumnModel().removeColumn(tablaHistorial.getColumnModel().getColumn(0));

        JPanel contenido = new JPanel(new BorderLayout(0, 10));
        contenido.setOpaque(false);

        JLabel encabezado = new JLabel(
                "<html><b>UNIVERSIDAD TECNOLÓGICA</b><br>LOG DE CONTROL Y REPOSITORIO DE REPORTES EMITIDOS</html>"
        );
        encabezado.setFont(UiTheme.MEDIUM_BOLD);
        encabezado.setForeground(UiTheme.TEXT);

        contenido.add(encabezado, BorderLayout.NORTH);
        contenido.add(UiFactory.scroll(tablaHistorial), BorderLayout.CENTER);

        btnAbrirPDF = UiFactory.primaryButton("Abrir PDF Seleccionado");
        btnImprimirHistorial = UiFactory.secondaryButton("Imprimir Historial");

        contenido.add(UiFactory.buttonBar(btnAbrirPDF, btnImprimirHistorial), BorderLayout.SOUTH);
        vista.add(contenido, BorderLayout.CENTER);
        body().add(vista);
        UiFactory.addGap(body(), 12);

        btnLimpiar.addActionListener(e -> limpiarFiltros());
    }

    private DatePicker crearDatePicker() {
        DatePickerSettings settings = new DatePickerSettings();
        settings.setFormatForDatesCommonEra("yyyy-MM-dd");
        settings.setAllowKeyboardEditing(false);

        DatePicker datePicker = new DatePicker(settings);
        datePicker.getComponentDateTextField().setFont(UiTheme.BASE);
        datePicker.getComponentToggleCalendarButton().setFont(UiTheme.BASE);
        return datePicker;
    }

    public void agregarListenerFiltros(ActionListener listener) {
        dpFechaDesde.addDateChangeListener(event -> listener.actionPerformed(null));
        dpFechaHasta.addDateChangeListener(event -> listener.actionPerformed(null));
    }

    public void limpiarFiltros() {
        dpFechaDesde.setDate(LocalDate.now().withDayOfYear(1));
        dpFechaHasta.setDate(LocalDate.now());
    }

    public String getFechaDesdeISO() {
        LocalDate fecha = dpFechaDesde.getDate();
        return (fecha != null) ? fecha.toString() : LocalDate.now().withDayOfYear(1).toString();
    }

    public String getFechaHastaISO() {
        LocalDate fecha = dpFechaHasta.getDate();
        return (fecha != null) ? fecha.toString() : LocalDate.now().toString();
    }

    public LocalDate getFechaDesde() {
        return dpFechaDesde.getDate();
    }

    public LocalDate getFechaHasta() {
        return dpFechaHasta.getDate();
    }

    public void marcarTipoSeleccionado(String tipoFiltro, String nombreLegible) {
        Color verdeSeleccion = new Color(0, 150, 64);

        resaltarCard(cardTodos, "TODOS".equalsIgnoreCase(tipoFiltro), verdeSeleccion);
        resaltarCard(cardInternos, "INTERNO".equalsIgnoreCase(tipoFiltro), verdeSeleccion);
        resaltarCard(cardExternos, "EXTERNO".equalsIgnoreCase(tipoFiltro), verdeSeleccion);

        if (lblFiltroActivo != null) {
            lblFiltroActivo.setText("Mostrando: " + nombreLegible);
        }
    }

    private void resaltarCard(JPanel card, boolean seleccionada, Color colorSeleccion) {
        if (card == null) {
            return;
        }
        Color color = seleccionada ? colorSeleccion : UiTheme.BORDER;
        card.setBorder(UiTheme.roundedBorder(color, UiTheme.RADIUS, 14, 14, 14, 14));
    }

    private JPanel reportCard(String titulo, String descripcion, JButton botonAccion) {
        JPanel card = UiFactory.card();
        JPanel stack = new JPanel();
        stack.setOpaque(false);
        stack.setLayout(new javax.swing.BoxLayout(stack, javax.swing.BoxLayout.Y_AXIS));

        JLabel lblTitulo = new JLabel("<html><b>" + titulo + "</b></html>");
        lblTitulo.setFont(UiTheme.BASE);
        lblTitulo.setForeground(UiTheme.TEXT);

        JLabel lblDesc = new JLabel(descripcion);
        lblDesc.setFont(UiTheme.SMALL);
        lblDesc.setForeground(UiTheme.MUTED);

        stack.add(lblTitulo);
        stack.add(javax.swing.Box.createVerticalStrut(4));
        stack.add(lblDesc);

        card.add(stack, BorderLayout.CENTER);
        card.add(UiFactory.buttonBar(botonAccion), BorderLayout.SOUTH);
        return card;
    }

    public void refrescarVistaPrevia(List<Evento> eventos) {
        modeloVistaPrevia.setRowCount(0);

        if (eventos != null) {
            int contador = 1;
            for (Evento e : eventos) {
                String horaFormateada = (e.hora() != null) ? e.hora().toString() : "";
                String fechaFormateada = (e.fecha() != null) ? e.fecha().toString() : "";

                String participantes = "";
                if (e.gruposParticipantes() != null && !e.gruposParticipantes().trim().isEmpty()) {
                    participantes = e.gruposParticipantes();
                } else if (e.nombreConvocatoria() != null && !e.nombreConvocatoria().trim().isEmpty()) {
                    String conv = e.nombreConvocatoria().trim();
                    if (conv.equalsIgnoreCase("POR_GRUPOS")) {
                        participantes = "Sin grupos asignados";
                    } else if (conv.equalsIgnoreCase("GENERAL")) {
                        participantes = "Comunidad Universitaria";
                    } else {
                        participantes = conv;
                    }
                } else {
                    participantes = "Comunidad Universitaria";
                }

                modeloVistaPrevia.addRow(new Object[]{
                    contador++,
                    fechaFormateada,
                    e.nombreEvento(),
                    participantes,
                    horaFormateada,
                    e.nombreLugar(),
                    e.nombreEstadoEvento()
                });
            }
        }
    }

    public void limpiarTablaVistaPrevia() {
        modeloVistaPrevia.setRowCount(0);
    }

    public void limpiarTablaHistorial() {
        modeloHistorial.setRowCount(0);
    }

    public DatePicker getDpFechaDesde() {
        return dpFechaDesde;
    }

    public DatePicker getDpFechaHasta() {
        return dpFechaHasta;
    }

    public JTable getTablaVistaPrevia() {
        return tablaVistaPrevia;
    }

    public DefaultTableModel getModeloVistaPrevia() {
        return modeloVistaPrevia;
    }

    public JTable getTablaHistorial() {
        return tablaHistorial;
    }

    public DefaultTableModel getModeloHistorial() {
        return modeloHistorial;
    }

    public JButton getBtnGenerarReporte() {
        return btnGenerarReporte;
    }

    public JButton getBtnLimpiar() {
        return btnLimpiar;
    }

    public JButton getBtnAbrirPDF() {
        return btnAbrirPDF;
    }

    public JButton getBtnImprimirHistorial() {
        return btnImprimirHistorial;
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
}