package prototipo.view;

import com.github.lgooddatepicker.components.DatePicker;
import com.github.lgooddatepicker.components.DatePickerSettings;
import com.github.lgooddatepicker.components.TimePicker;
import com.github.lgooddatepicker.components.TimePickerSettings;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.Scrollable;
import javax.swing.border.EmptyBorder;
import prototipo.model.ComboItem;
import prototipo.model.Evento;
import prototipo.model.Grupo;
import prototipo.model.ProgramaEducativo;
import prototipo.model.SistemaModel;

public class EventoDialog extends JDialog {

    private JTextField txtNombre;
    private DatePicker datePickerFecha;
    private TimePicker timePickerHora;
    private JTextField txtLugar;
    private JTextArea txtDescripcion;

    private JComboBox<ComboItem> cbTipo;
    private JComboBox<ComboItem> cbEstado;
    private JComboBox<ComboItem> cbConvocatoria;
    private JComboBox<ProgramaEducativo> cbPrograma;

    // Referencias a etiquetas dinámicas
    private JLabel lblConvocatoria;
    private JLabel lblPrograma;

    private JPanel panelPrograma;
    private JPanel panelGrupos;
    private JPanel panelCondicionalGrupos;
    private JPanel panelResumenGrupos;

    private final Map<Integer, Set<String>> seleccionesPorPrograma = new HashMap<>();
    private final List<JCheckBox> listaCheckboxesGrupos = new ArrayList<>();
    private ProgramaEducativo programaMostrado;

    private JButton btnGuardar;
    private JButton btnCancelar;

    private javax.swing.JWindow overlay;

    private Evento evento;
    private int idEvento = 0;
    private final SistemaModel sistemaModel;
    private final List<String> nombresLugares;

    private Integer idMotivoCancelacionOriginal = null;
    private String motivoCancelacionOriginal = null;
    private int idUsuarioOriginal;
    private String nombreUsuarioOriginal;

    private static final String CLAVE_POR_GRUPOS = "POR_GRUPOS";
    private boolean cargandoDatos = false;

    /**
     * El controlador entrega los catálogos ya cargados: la vista solo los presenta
     * y no realiza consultas a la base de datos.
     */
    public EventoDialog(JFrame parent, Evento base, SistemaModel model,
                        List<String> nombresLugares, List<ComboItem> tiposEvento,
                        List<ComboItem> estadosEvento, List<ComboItem> tiposConvocatoria,
                        int idUsuarioSesion, String nombreUsuarioSesion) {
        super(parent, "", true);

        this.sistemaModel = model;
        this.nombresLugares = nombresLugares != null ? nombresLugares : List.of();
        this.idUsuarioOriginal = idUsuarioSesion;
        this.nombreUsuarioOriginal = nombreUsuarioSesion;
        boolean esEdicion = base != null;

        setUndecorated(true);
        try {
            setBackground(new Color(0, 0, 0, 0));
        } catch (UnsupportedOperationException ignored) {
        }
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(720, 580));
        setLocationRelativeTo(parent);
        getContentPane().setBackground(Color.WHITE);

        JPanel principal = new UiFactory.RoundedPanel(new BorderLayout(0, 16), UiTheme.RADIUS);
        principal.setBackground(Color.WHITE);
        principal.setBorder(BorderFactory.createCompoundBorder(
                UiTheme.roundedBorder(UiTheme.BORDER, UiTheme.RADIUS, 0, 0, 0, 0),
                new EmptyBorder(22, 26, 20, 26)
        ));
        setContentPane(principal);
        getRootPane().setOpaque(false);

        getRootPane().registerKeyboardAction(
                e -> dispose(),
                javax.swing.KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_ESCAPE, 0),
                javax.swing.JComponent.WHEN_IN_FOCUSED_WINDOW
        );

        addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                setShape(new java.awt.geom.RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), UiTheme.RADIUS, UiTheme.RADIUS));
            }
        });

        principal.add(construirEncabezado(esEdicion), BorderLayout.NORTH);

        txtNombre = campoConPlaceholder("Ej: Verbena 'Fiestas Decembrinas' ");
       txtLugar = campoConPlaceholder("Aula 204, Auditorio...");

// El controlador ya cargó los lugares disponibles
AutoCompletadorExcel.aplicar(txtLugar, nombresLugares);

        DatePickerSettings dateSettings = new DatePickerSettings(new Locale("es", "ES"));
        dateSettings.setFormatForDatesCommonEra("yyyy-MM-dd");
        dateSettings.setAllowKeyboardEditing(true);
        datePickerFecha = new DatePicker(dateSettings);
        estilizarComponenteAltura(datePickerFecha);
        datePickerFecha.setDateToToday();

        TimePickerSettings timeSettings = new TimePickerSettings(new Locale("es", "ES"));
        timeSettings.setFormatForDisplayTime("HH:mm");
        timeSettings.setFormatForMenuTimes("HH:mm");
        timeSettings.generatePotentialMenuTimes(TimePickerSettings.TimeIncrement.FifteenMinutes, null, null);
        timePickerHora = new TimePicker(timeSettings);
        estilizarComponenteAltura(timePickerHora);
        timePickerHora.setTimeToNow();

        cbTipo = new JComboBox<>();
        cbEstado = new JComboBox<>();
        cbConvocatoria = new JComboBox<>();
        estilizarCombo(cbTipo);
        estilizarCombo(cbEstado);
        estilizarCombo(cbConvocatoria);

        aplicarFormatoOracion(cbTipo);
        aplicarFormatoOracion(cbEstado);
        aplicarFormatoOracion(cbConvocatoria);

        for (ComboItem item : tiposEvento != null ? tiposEvento : List.<ComboItem>of()) {
            cbTipo.addItem(item);
        }
        for (ComboItem item : estadosEvento != null ? estadosEvento : List.<ComboItem>of()) {
            cbEstado.addItem(item);
        }
        for (ComboItem item : tiposConvocatoria != null ? tiposConvocatoria : List.<ComboItem>of()) {
            cbConvocatoria.addItem(item);
        }

        txtDescripcion = new JTextArea(4, 20);
        txtDescripcion.setLineWrap(true);
        txtDescripcion.setWrapStyleWord(true);
        txtDescripcion.setFont(UiTheme.BASE);
        txtDescripcion.setBorder(new EmptyBorder(8, 10, 8, 10));

        btnGuardar = UiFactory.primaryButton("Guardar Evento");
        btnCancelar = UiFactory.secondaryButton("Cancelar");

        panelPrograma = new JPanel(new BorderLayout());
        panelPrograma.setOpaque(false);
        panelGrupos = new JPanel(new GridLayout(0, 3, 6, 4));
        panelGrupos.setOpaque(false);

        cbPrograma = new JComboBox<>();
        estilizarCombo(cbPrograma);
        for (ProgramaEducativo pe : sistemaModel.programas()) {
            cbPrograma.addItem(pe);
        }
        panelPrograma.add(cbPrograma, BorderLayout.CENTER);

        panelResumenGrupos = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 6));
        panelResumenGrupos.setOpaque(false);

        lblPrograma = new JLabel("Programa Educativo Responsable");
        lblPrograma.setFont(UiTheme.MEDIUM_BOLD);
        lblPrograma.setForeground(UiTheme.TEXT);

        lblConvocatoria = new JLabel("Modalidad");
        lblConvocatoria.setFont(UiTheme.MEDIUM_BOLD);
        lblConvocatoria.setForeground(UiTheme.TEXT);

        panelCondicionalGrupos = new JPanel();
        panelCondicionalGrupos.setOpaque(false);
        panelCondicionalGrupos.setLayout(new BoxLayout(panelCondicionalGrupos, BoxLayout.Y_AXIS));
        panelCondicionalGrupos.setBorder(new EmptyBorder(14, 0, 0, 0));
        panelCondicionalGrupos.add(bloqueConEtiqueta(lblPrograma, panelPrograma));
        panelCondicionalGrupos.add(Box.createVerticalStrut(10));
        panelCondicionalGrupos.add(bloque("Grupos del Programa Seleccionado", panelGrupos));
        panelCondicionalGrupos.add(Box.createVerticalStrut(10));
        panelCondicionalGrupos.add(bloque("Total de Grupos Seleccionados (Todos los Programas)", panelResumenGrupos));

        cbTipo.addActionListener(e -> actualizarEtiquetasDinamicas());

        cbPrograma.addActionListener(e -> {
            if (!cargandoDatos) {
                cambiarPrograma();
            }
        });

        cbConvocatoria.addActionListener(e -> {
            if (!cargandoDatos) {
                actualizarEstadoFormulario();
            }
        });

        if (esEdicion) {
            cargandoDatos = true;

            this.idEvento = base.idEvento();
            txtNombre.setText(base.nombreEvento());

            this.idMotivoCancelacionOriginal = base.idMotivoCancelacion();
            this.motivoCancelacionOriginal = base.motivoCancelacion();
            this.idUsuarioOriginal = base.idUsuario();
            this.nombreUsuarioOriginal = base.nombreUsuario();

            if (base.fecha() != null) {
                datePickerFecha.setDate(base.fecha());
            }
            if (base.hora() != null) {
                timePickerHora.setTime(base.hora());
            }

            txtLugar.setText(base.nombreLugar());
            txtDescripcion.setText(base.descripcion());

            seleccionarComboPorId(cbTipo, base.idTipoEvento());
            seleccionarComboPorId(cbEstado, base.idEstadoEvento());
            seleccionarComboPorId(cbConvocatoria, base.idTipoConvocatoria());

            Set<String> gruposPrevios = parsearGruposAsignados(base.gruposParticipantes());
            mapearGruposPrevios(gruposPrevios);

            cargandoDatos = false;
        }

        actualizarGruposPorPrograma();

        JPanel formulario = new PanelFormularioAnchoCompleto();
        formulario.setOpaque(true);
        formulario.setBackground(Color.WHITE);
        formulario.setLayout(new BoxLayout(formulario, BoxLayout.Y_AXIS));

        formulario.add(bloque("Nombre del Evento", txtNombre));
        formulario.add(Box.createVerticalStrut(14));

        JScrollPane scrollDescripcion = new JScrollPane(txtDescripcion);
        scrollDescripcion.setPreferredSize(new Dimension(300, 80));
        scrollDescripcion.setBorder(UiTheme.fieldBorder());
        scrollDescripcion.setBackground(Color.WHITE);
        scrollDescripcion.getViewport().setBackground(Color.WHITE);
        txtDescripcion.setBackground(Color.WHITE);
        formulario.add(bloque("Descripción detallada", scrollDescripcion));
        formulario.add(Box.createVerticalStrut(14));

        formulario.add(filaDeTres(
                bloque("Fecha", datePickerFecha),
                bloque("Hora de Inicio", timePickerHora),
                bloque("Ubicación / Lugar", txtLugar)
        ));
        formulario.add(Box.createVerticalStrut(14));

        formulario.add(filaDeTres(
                bloque("Categoría", cbTipo),
                bloqueConEtiqueta(lblConvocatoria, cbConvocatoria),
                bloque("Estado", cbEstado)
        ));

        formulario.add(panelCondicionalGrupos);

        JScrollPane scrollFormulario = new JScrollPane(formulario);
        scrollFormulario.setBorder(null);
        scrollFormulario.setBackground(Color.WHITE);
        scrollFormulario.getViewport().setBackground(Color.WHITE);
        scrollFormulario.getVerticalScrollBar().setUnitIncrement(14);
        scrollFormulario.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_NEVER);
        scrollFormulario.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        principal.add(scrollFormulario, BorderLayout.CENTER);

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        panelBotones.setOpaque(false);
        panelBotones.setBorder(new EmptyBorder(16, 0, 0, 0));
        panelBotones.add(btnCancelar);
        panelBotones.add(btnGuardar);
        principal.add(panelBotones, BorderLayout.SOUTH);

        btnCancelar.addActionListener(e -> dispose());
        btnGuardar.addActionListener(e -> guardarEvento());

        actualizarEtiquetasDinamicas();
        actualizarEstadoFormulario();
        pack();
        centrarEnPantalla();

        crearOverlayOscuro(parent);
    }

    private void actualizarEtiquetasDinamicas() {
        // Protección contra llamadas tempranas antes de instanciar los componentes
        if (lblConvocatoria == null || lblPrograma == null) {
            return;
        }

        ComboItem catSeleccionada = (ComboItem) cbTipo.getSelectedItem();
        String categoria = catSeleccionada != null ? catSeleccionada.getNombre() : "";

        if ("INTERNO".equalsIgnoreCase(categoria)) {
            lblConvocatoria.setText("Modalidad");
            lblPrograma.setText("Programa Educativo Responsable");
        } else {
            lblConvocatoria.setText("Modalidad");
            lblPrograma.setText("Programa Educativo Participante");
        }
    }

    private JPanel bloqueConEtiqueta(JLabel lbl, Component campo) {
        JPanel bloque = new JPanel(new BorderLayout(0, 6));
        bloque.setOpaque(false);
        bloque.add(lbl, BorderLayout.NORTH);
        bloque.add(campo, BorderLayout.CENTER);
        return bloque;
    }

    private void centrarEnPantalla() {
        java.awt.Window owner = getOwner();
        java.awt.Rectangle limites = obtenerLimitesPantalla(owner);

        int x = limites.x + (limites.width - getWidth()) / 2;
        int y = limites.y + (limites.height - getHeight()) / 2;

        setLocation(Math.max(limites.x, x), Math.max(limites.y, y));
    }

    private void ajustarTamanoYCentrar() {
        java.awt.Point centroAnterior = new java.awt.Point(
                getX() + getWidth() / 2,
                getY() + getHeight() / 2
        );

        pack();

        java.awt.Rectangle limites = obtenerLimitesPantalla(getOwner());
        int nuevoAncho = getWidth();
        int nuevoAlto = getHeight();

        int x = centroAnterior.x - nuevoAncho / 2;
        int y = centroAnterior.y - nuevoAlto / 2;

        if (x < limites.x) {
            x = limites.x;
        }
        if (y < limites.y) {
            y = limites.y;
        }
        if (x + nuevoAncho > limites.x + limites.width) {
            x = limites.x + limites.width - nuevoAncho;
        }
        if (y + nuevoAlto > limites.y + limites.height) {
            y = limites.y + limites.height - nuevoAlto;
        }

        setLocation(x, y);
    }

    private java.awt.Rectangle obtenerLimitesPantalla(java.awt.Window referencia) {
        java.awt.GraphicsConfiguration gc = null;

        if (referencia != null) {
            gc = referencia.getGraphicsConfiguration();
        }
        if (gc == null) {
            gc = getGraphicsConfiguration();
        }
        if (gc == null) {
            gc = java.awt.GraphicsEnvironment.getLocalGraphicsEnvironment()
                    .getDefaultScreenDevice().getDefaultConfiguration();
        }

        java.awt.Rectangle limites = new java.awt.Rectangle(gc.getBounds());
        java.awt.Insets insets = java.awt.Toolkit.getDefaultToolkit().getScreenInsets(gc);

        limites.x += insets.left;
        limites.y += insets.top;
        limites.width -= (insets.left + insets.right);
        limites.height -= (insets.top + insets.bottom);

        return limites;
    }

    private void crearOverlayOscuro(java.awt.Window owner) {
        if (owner == null) {
            return;
        }
        overlay = new javax.swing.JWindow(owner);
        try {
            overlay.setBackground(new Color(0, 0, 0, 110));
        } catch (UnsupportedOperationException ex) {
            overlay = null;
            return;
        }
        java.awt.Point loc = owner.getLocation();
        overlay.setBounds(loc.x, loc.y, owner.getWidth(), owner.getHeight());
        overlay.setVisible(true);
        overlay.toFront();
        toFront();
    }

    @Override
    public void dispose() {
        if (overlay != null) {
            overlay.dispose();
            overlay = null;
        }
        super.dispose();
    }

    private JPanel construirEncabezado(boolean esEdicion) {
        JPanel encabezado = new JPanel(new BorderLayout());
        encabezado.setOpaque(false);

        JPanel textos = new JPanel();
        textos.setOpaque(false);
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));

        JPanel filaTitulo = new JPanel();
        filaTitulo.setOpaque(false);
        filaTitulo.setLayout(new BoxLayout(filaTitulo, BoxLayout.X_AXIS));

        JLabel titulo;
        if (esEdicion) {
            javax.swing.ImageIcon iconoEditar = UiFactory.icon("/prototipo/view/icon_editar.png", 20);
            if (iconoEditar != null) {
                JLabel lblIcono = new JLabel(iconoEditar);
                lblIcono.setBorder(new EmptyBorder(0, 0, 0, 8));
                filaTitulo.add(lblIcono);
            }
            titulo = new JLabel("Editar Evento");
        } else {
            javax.swing.ImageIcon iconoMas = UiFactory.icon("/prototipo/view/icon_mas.png", 20);
            if (iconoMas != null) {
                JLabel lblIcono = new JLabel(iconoMas);
                lblIcono.setBorder(new EmptyBorder(0, 0, 0, 8));
                filaTitulo.add(lblIcono);
            }
            titulo = new JLabel("Registrar Nuevo Evento");
        }
        titulo.setFont(new Font(UiTheme.FONT_FAMILY, Font.BOLD, 20));
        titulo.setForeground(UiTheme.TEXT);
        filaTitulo.add(titulo);

        JLabel subtitulo = new JLabel("Complete los detalles del evento para publicarlo en la cartelera universitaria.");
        subtitulo.setFont(UiTheme.SMALL);
        subtitulo.setForeground(UiTheme.MUTED);
        subtitulo.setBorder(new EmptyBorder(4, 0, 0, 0));

        textos.add(UiFactory.alaIzquierda(filaTitulo));
        textos.add(UiFactory.alaIzquierda(subtitulo));

        encabezado.add(textos, BorderLayout.CENTER);

        JPanel contenedor = new JPanel(new BorderLayout());
        contenedor.setOpaque(false);
        contenedor.add(encabezado, BorderLayout.CENTER);
        contenedor.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UiTheme.BORDER),
                new EmptyBorder(0, 0, 14, 0)
        ));

        return contenedor;
    }

    private static class PanelFormularioAnchoCompleto extends JPanel implements Scrollable {

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(java.awt.Rectangle visibleRect, int orientation, int direction) {
            return 16;
        }

        @Override
        public int getScrollableBlockIncrement(java.awt.Rectangle visibleRect, int orientation, int direction) {
            return 100;
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }

    private JPanel bloque(String etiqueta, Component campo) {
        JLabel lbl = new JLabel(etiqueta);
        lbl.setFont(UiTheme.MEDIUM_BOLD);
        lbl.setForeground(UiTheme.TEXT);
        return bloqueConEtiqueta(lbl, campo);
    }

    private JPanel filaDeTres(JPanel a, JPanel b, JPanel c) {
        JPanel fila = new JPanel(new GridLayout(1, 3, 14, 0));
        fila.setOpaque(false);
        fila.add(a);
        fila.add(b);
        fila.add(c);
        return fila;
    }

    private void estilizarComponenteAltura(Component c) {
        Dimension d = c.getPreferredSize();
        c.setPreferredSize(new Dimension(d.width, 38));
        c.setBackground(Color.WHITE);
    }

    private void estilizarCombo(JComboBox<?> combo) {
        combo.setFont(UiTheme.BASE);
        combo.setBackground(Color.WHITE);
        combo.setBorder(UiTheme.roundedBorder(UiTheme.BORDER, UiTheme.RADIUS, 4, 8, 4, 8));
        combo.setPreferredSize(new Dimension(combo.getPreferredSize().width, 38));
    }

    private void aplicarFormatoOracion(JComboBox<ComboItem> combo) {
        combo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                    boolean isSelected, boolean cellHasFocus) {
                String texto = (value instanceof ComboItem) ? formatoOracion(((ComboItem) value).getNombre()) : "";
                return super.getListCellRendererComponent(list, texto, index, isSelected, cellHasFocus);
            }
        });
    }

    private String formatoOracion(String texto) {
        if (texto == null || texto.isEmpty()) {
            return texto;
        }
        String plano = texto.replace('_', ' ').toLowerCase(new Locale("es", "ES"));
        return Character.toUpperCase(plano.charAt(0)) + plano.substring(1);
    }

    private JTextField campoConPlaceholder(String placeholder) {
        JTextField campo = new JTextField() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getText().isEmpty() && !isFocusOwner()) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(UiTheme.TEXT_MUTED);
                    g2.setFont(getFont());
                    FontMetrics fm = g2.getFontMetrics();
                    Insets ins = getInsets();
                    int x = ins.left + 2;
                    int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                    g2.drawString(placeholder, x, y);
                    g2.dispose();
                }
            }
        };
        campo.setFont(UiTheme.BASE);
        campo.setForeground(UiTheme.TEXT);
        campo.setBackground(Color.WHITE);
        campo.setBorder(UiTheme.fieldBorder());
        campo.setPreferredSize(new Dimension(campo.getPreferredSize().width, 38));
        campo.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                campo.repaint();
            }

            @Override
            public void focusLost(FocusEvent e) {
                campo.repaint();
            }
        });
        return campo;
    }

    private void seleccionarComboPorId(JComboBox<ComboItem> combo, int id) {
        for (int i = 0; i < combo.getItemCount(); i++) {
            ComboItem item = combo.getItemAt(i);
            if (item.getId() == id) {
                combo.setSelectedIndex(i);
                break;
            }
        }
    }

    private void actualizarEstadoFormulario() {
        ComboItem conv = (ComboItem) cbConvocatoria.getSelectedItem();
        boolean esPorGrupos = conv != null && CLAVE_POR_GRUPOS.equalsIgnoreCase(conv.getNombre());

        panelCondicionalGrupos.setVisible(esPorGrupos);

        cbPrograma.setEnabled(esPorGrupos);
        for (JCheckBox chk : listaCheckboxesGrupos) {
            chk.setEnabled(esPorGrupos);
        }

        if (isDisplayable() && getWidth() > 0 && getHeight() > 0) {
            ajustarTamanoYCentrar();
        } else {
            revalidate();
            repaint();
        }
    }

    private boolean validarFormulario() {
        if (txtNombre.getText().trim().isEmpty()) {
            WarningDialog.mostrar(this, "Ingrese el nombre del evento");
            txtNombre.requestFocus();
            return false;
        }

        if (datePickerFecha.getDate() == null) {
            JOptionPane.showMessageDialog(this, "Seleccione una fecha válida para el evento.", "Fecha Requerida", JOptionPane.WARNING_MESSAGE);
            return false;
        }

        if (timePickerHora.getTime() == null) {
            JOptionPane.showMessageDialog(this, "Seleccione una hora válida para el evento.", "Hora Requerida", JOptionPane.WARNING_MESSAGE);
            return false;
        }

        if (txtLugar.getText().trim().isEmpty()) {
            WarningDialog.mostrar(this, "Ingrese el lugar", "/prototipo/view/icon_ubicacion.gif");
            txtLugar.requestFocus();
            return false;
        }

        ComboItem conv = (ComboItem) cbConvocatoria.getSelectedItem();
        if (conv != null && CLAVE_POR_GRUPOS.equalsIgnoreCase(conv.getNombre()) && obtenerGruposSeleccionados().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Seleccione al menos un grupo académico.", "Selección Requerida", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        return true;
    }

    public Evento getEvento() {
        return evento;
    }

    public void guardarEstadoCheckboxesActuales() {

        if (programaMostrado == null) {
            return;
        }

        Set<String> seleccionados = seleccionesPorPrograma.computeIfAbsent(programaMostrado.idPrograma(), k -> new HashSet<>());

        for (JCheckBox chk : listaCheckboxesGrupos) {
            String nombreGrupo = chk.getText().trim();
            if (chk.isSelected()) {
                seleccionados.add(nombreGrupo);
            } else {
                seleccionados.remove(nombreGrupo);
            }
        }
        actualizarBadgesResumen();
    }

    private void cambiarPrograma() {
        guardarEstadoCheckboxesActuales();
        actualizarGruposPorPrograma();
    }

    public List<String> obtenerGruposSeleccionados() {
        guardarEstadoCheckboxesActuales();
        List<String> todos = new ArrayList<>();
        for (Set<String> set : seleccionesPorPrograma.values()) {
            todos.addAll(set);
        }
        return todos;
    }

    private void guardarEvento() {
        if (!validarFormulario()) {
            return;
        }

        try {
            String nombre = txtNombre.getText().trim();
            LocalDate fecha = datePickerFecha.getDate();
            LocalTime hora = timePickerHora.getTime();

            String nombreLugar = txtLugar.getText().trim();
            String descripcion = txtDescripcion.getText().trim();

            ComboItem tipoItem = (ComboItem) cbTipo.getSelectedItem();
            ComboItem estadoItem = (ComboItem) cbEstado.getSelectedItem();
            ComboItem convItem = (ComboItem) cbConvocatoria.getSelectedItem();

            evento = new Evento(
                    this.idEvento,
                    nombre,
                    tipoItem != null ? tipoItem.getId() : 1,
                    tipoItem != null ? tipoItem.getNombre() : "",
                    fecha,
                    hora,
                    0,
                    nombreLugar,
                    descripcion,
                    estadoItem != null ? estadoItem.getId() : 1,
                    estadoItem != null ? estadoItem.getNombre() : "",
                    convItem != null ? convItem.getId() : 1,
                    convItem != null ? convItem.getNombre() : "",
                    idMotivoCancelacionOriginal,
                    motivoCancelacionOriginal,
                    idUsuarioOriginal,
                    nombreUsuarioOriginal,
                    null
            );

            dispose();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error al procesar los datos: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private Set<String> parsearGruposAsignados(String textoGrupos) {
        Set<String> resultado = new HashSet<>();
        if (textoGrupos == null || textoGrupos.isBlank()) {
            return resultado;
        }
        for (String nombre : textoGrupos.split(",")) {
            String limpio = nombre.trim();
            if (!limpio.isEmpty()) {
                resultado.add(limpio);
            }
        }
        return resultado;
    }

    private void mapearGruposPrevios(Set<String> nombresGrupos) {
        seleccionesPorPrograma.clear();
        for (Grupo g : sistemaModel.grupos()) {
            if (nombresGrupos.contains(g.nombre())) {
                seleccionesPorPrograma
                        .computeIfAbsent(g.idPrograma(), k -> new HashSet<>())
                        .add(g.nombre());
            }
        }
    }

    private void actualizarGruposPorPrograma() {
        panelGrupos.removeAll();
        listaCheckboxesGrupos.clear();

        ProgramaEducativo programaSeleccionado = (ProgramaEducativo) cbPrograma.getSelectedItem();
        programaMostrado = programaSeleccionado;

        if (programaSeleccionado != null) {
            int idProg = programaSeleccionado.idPrograma();
            Set<String> seleccionadosEnEstePrograma = seleccionesPorPrograma.getOrDefault(idProg, new HashSet<>());

            List<Grupo> gruposFiltrados = sistemaModel.grupos().stream()
                    .filter(g -> g.idPrograma() == idProg)
                    .toList();

            for (Grupo g : gruposFiltrados) {
                JCheckBox chk = new JCheckBox(g.nombre());
                chk.setOpaque(false);
                chk.setFont(UiTheme.BASE);

                if (seleccionadosEnEstePrograma.contains(g.nombre())) {
                    chk.setSelected(true);
                }

                chk.addActionListener(e -> guardarEstadoCheckboxesActuales());

                listaCheckboxesGrupos.add(chk);
                panelGrupos.add(chk);
            }
        }

        panelGrupos.revalidate();
        panelGrupos.repaint();
        actualizarBadgesResumen();
        actualizarEstadoFormulario();
    }

    private void actualizarBadgesResumen() {
        panelResumenGrupos.removeAll();

        for (Map.Entry<Integer, Set<String>> entry : seleccionesPorPrograma.entrySet()) {
            for (String grupo : entry.getValue()) {
                JPanel badge = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
                badge.setBackground(new Color(238, 242, 255));
                badge.setBorder(UiTheme.roundedBorder(new Color(199, 210, 254), UiTheme.RADIUS, 2, 6, 2, 6));

                JLabel lbl = new JLabel(grupo);
                lbl.setFont(UiTheme.SMALL);
                lbl.setForeground(new Color(67, 56, 202));

                JButton btnEliminar = new JButton("×");
                btnEliminar.setBorder(null);
                btnEliminar.setContentAreaFilled(false);
                btnEliminar.setFont(new Font("SansSerif", Font.BOLD, 12));
                btnEliminar.setForeground(new Color(99, 102, 241));
                btnEliminar.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
                btnEliminar.addActionListener(e -> removerGrupoGlobalmente(grupo));

                badge.add(lbl);
                badge.add(btnEliminar);
                panelResumenGrupos.add(badge);
            }
        }

        panelResumenGrupos.revalidate();
        panelResumenGrupos.repaint();

        if (isDisplayable() && getWidth() > 0 && getHeight() > 0) {
            ajustarTamanoYCentrar();
        }
    }

    private void removerGrupoGlobalmente(String nombreGrupo) {
        for (Set<String> set : seleccionesPorPrograma.values()) {
            set.remove(nombreGrupo);
        }
        actualizarGruposPorPrograma();
    }
}
