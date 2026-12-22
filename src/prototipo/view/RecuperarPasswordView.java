package prototipo.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Frame;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.Window;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyEvent;
import java.awt.geom.RoundRectangle2D;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.JWindow;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

public class RecuperarPasswordView extends JDialog {

    private static final String ICONO_ESCUDO = "/prototipo/view/icon_escudo_check.png";
    private static final String ICONO_USUARIO = "/prototipo/view/icon_user.png";
    private static final String ICONO_CANDADO = "/prototipo/view/icon_lock.png";

    private static final Color BADGE_FONDO = new Color(220, 252, 231);
    private static final Color BADGE_ICONO = new Color(5, 150, 105);

    private static final int ANCHO_CONTENIDO = 465;

    private final JPanel panelContenedor;
    private final JPanel paso1Panel;
    private final JPanel paso2Panel;
    private JWindow overlay;

    // --- COMPONENTES PASO 1 ---
    private JTextField txtUsuario;
    private JButton btnBuscarUsuario;
    private JButton btnCancelarPaso1;

    // --- COMPONENTES PASO 2 ---
    private JLabel lblPreguntaSeguridad;
    private JTextField txtRespuesta;
    private JPasswordField txtNuevaPassword;
    private JPasswordField txtConfirmarPassword;
    private JButton btnCambiarPassword;
    private JButton btnVolverPaso1;

    public RecuperarPasswordView(Frame parent) {
        super(parent, ModalityType.APPLICATION_MODAL);
        setUndecorated(true);
        try {
            setBackground(new Color(0, 0, 0, 0));
        } catch (UnsupportedOperationException ignored) {
        }
        setResizable(false);

        UiFactory.RoundedPanel tarjeta = new UiFactory.RoundedPanel(new BorderLayout(0, 0), UiTheme.RADIUS);
        tarjeta.setBackground(UiTheme.SURFACE);
        tarjeta.setBorder(UiTheme.roundedBorder(UiTheme.BORDER, UiTheme.RADIUS, 34, 34, 26, 34));

        paso1Panel = crearPaso1Panel();
        paso2Panel = crearPaso2Panel();

        panelContenedor = new JPanel(new BorderLayout());
        panelContenedor.setOpaque(false);

        tarjeta.add(panelContenedor, BorderLayout.CENTER);

        setContentPane(tarjeta);
        getRootPane().setOpaque(false);

        addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                setShape(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), UiTheme.RADIUS, UiTheme.RADIUS));
            }
        });

        getRootPane().registerKeyboardAction(
                e -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW
        );

        crearOverlayOscuro(parent);
        mostrarPaso1();
    }

    // --- ENCABEZADO (icono + título + descripción) ---

    private JComponent crearBadgeIcono() {
        JPanel badge = new UiFactory.RoundedPanel(new BorderLayout(), 12);
        badge.setBackground(BADGE_FONDO);
        badge.setPreferredSize(new Dimension(44, 44));
        badge.setMaximumSize(new Dimension(44, 44));
        badge.setMinimumSize(new Dimension(44, 44));

        ImageIcon icono = UiFactory.icon(ICONO_ESCUDO, 22, BADGE_ICONO);
        JLabel lblIcono = new JLabel(icono, SwingConstants.CENTER);
        badge.add(lblIcono, BorderLayout.CENTER);
        return badge;
    }

    private JPanel crearEncabezado(String paso, String descripcion) {
        JPanel header = new JPanel(new BorderLayout(14, 0));
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(0, 0, 22, 0));

        header.add(crearBadgeIcono(), BorderLayout.WEST);

        JPanel textos = new JPanel();
        textos.setOpaque(false);
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));

        JLabel lblPaso = new JLabel(paso);
        lblPaso.setFont(new Font(UiTheme.FONT_FAMILY, Font.BOLD, 17));
        lblPaso.setForeground(UiTheme.TEXT);
        lblPaso.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblDescripcion = new JLabel("<html><div style='width:378px;'>" + descripcion + "</div></html>");
        lblDescripcion.setFont(UiTheme.SMALL);
        lblDescripcion.setForeground(UiTheme.MUTED);
        lblDescripcion.setBorder(new EmptyBorder(4, 0, 0, 0));
        lblDescripcion.setAlignmentX(Component.LEFT_ALIGNMENT);

        textos.add(lblPaso);
        textos.add(lblDescripcion);

        header.add(textos, BorderLayout.CENTER);
        return header;
    }

    // --- CAMPOS CON ETIQUETA + ICONO ---

    private JLabel crearEtiquetaConIcono(String rutaIcono, String texto) {
        ImageIcon icono = UiFactory.icon(rutaIcono, 15, UiTheme.MUTED);
        JLabel lbl = new JLabel(texto, icono, SwingConstants.LEFT);
        lbl.setIconTextGap(7);
        lbl.setFont(UiTheme.MEDIUM_BOLD);
        lbl.setForeground(UiTheme.TEXT);
        return lbl;
    }

    private JPanel campoConEtiqueta(String rutaIcono, String etiqueta, JComponent campo) {
        JPanel bloque = new JPanel(new BorderLayout(0, 8));
        bloque.setOpaque(false);
        bloque.add(crearEtiquetaConIcono(rutaIcono, etiqueta), BorderLayout.NORTH);
        bloque.add(campo, BorderLayout.CENTER);
        bloque.setMaximumSize(new Dimension(Integer.MAX_VALUE, bloque.getPreferredSize().height));
        return bloque;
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
        estilizarCampo(campo);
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

    private void estilizarCampo(JTextField campo) {
        campo.setFont(UiTheme.BASE);
        campo.setForeground(UiTheme.TEXT);
        campo.setBackground(Color.WHITE);
        campo.setBorder(UiTheme.fieldBorder());
        campo.setPreferredSize(new Dimension(campo.getPreferredSize().width, 40));
    }

    private JLabel crearTextoAyuda(String texto) {
        JLabel lbl = new JLabel("<html><div style='width:408px;'>" + texto.toUpperCase() + "</div></html>");
        lbl.setFont(new Font(UiTheme.FONT_FAMILY, Font.PLAIN, 11));
        lbl.setForeground(UiTheme.TEXT_MUTED);
        return lbl;
    }

    // --- PASO 1 ---

    private JPanel crearPaso1Panel() {
        JPanel panel = new JPanel(new BorderLayout(0, 0));
        panel.setOpaque(false);

        panel.add(crearEncabezado("Paso 1",
                "Ingrese su nombre de usuario para buscar su pregunta de seguridad."), BorderLayout.NORTH);

        JPanel centro = new JPanel();
        centro.setOpaque(false);
        centro.setLayout(new BoxLayout(centro, BoxLayout.Y_AXIS));

        txtUsuario = campoConPlaceholder("ej. jdoe@empresa.com");
        centro.add(campoConEtiqueta(ICONO_USUARIO, "Usuario:", txtUsuario));
        centro.add(Box.createVerticalStrut(10));
        centro.add(crearTextoAyuda("Asegúrese de escribir su identificador correctamente."));
        centro.add(Box.createVerticalGlue());

        panel.add(centro, BorderLayout.CENTER);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        botones.setOpaque(false);
        botones.setBorder(new EmptyBorder(24, 0, 0, 0));
        btnCancelarPaso1 = UiFactory.secondaryButton("Cancelar");
        btnBuscarUsuario = UiFactory.primaryButton("Buscar");
        botones.add(btnCancelarPaso1);
        botones.add(btnBuscarUsuario);
        panel.add(botones, BorderLayout.SOUTH);

        fijarAnchoContenido(panel);
        return panel;
    }

    // --- PASO 2 ---

    private JPanel crearPaso2Panel() {
        JPanel panel = new JPanel(new BorderLayout(0, 0));
        panel.setOpaque(false);

        panel.add(crearEncabezado("Paso 2",
                "Responda la pregunta de seguridad para restablecer su contraseña."), BorderLayout.NORTH);

        JPanel centro = new JPanel();
        centro.setOpaque(false);
        centro.setLayout(new BoxLayout(centro, BoxLayout.Y_AXIS));

        JPanel cajaPregunta = new UiFactory.RoundedPanel(new BorderLayout(), 10);
        cajaPregunta.setBackground(UiTheme.SELECTED);
        cajaPregunta.setBorder(new EmptyBorder(10, 12, 10, 12));
        lblPreguntaSeguridad = new JLabel("-");
        lblPreguntaSeguridad.setFont(UiTheme.SMALL_BOLD);
        lblPreguntaSeguridad.setForeground(UiTheme.PRIMARY_DARK);
        cajaPregunta.add(lblPreguntaSeguridad, BorderLayout.CENTER);
        centro.add(campoConEtiqueta(ICONO_USUARIO, "Pregunta de seguridad:", cajaPregunta));
        centro.add(Box.createVerticalStrut(14));

        txtRespuesta = campoConPlaceholder("Escriba su respuesta");
        centro.add(campoConEtiqueta(ICONO_USUARIO, "Respuesta:", txtRespuesta));
        centro.add(Box.createVerticalStrut(14));

        txtNuevaPassword = new JPasswordField();
        estilizarCampo(txtNuevaPassword);
        centro.add(campoConEtiqueta(ICONO_CANDADO, "Nueva contraseña:", txtNuevaPassword));
        centro.add(Box.createVerticalStrut(14));

        txtConfirmarPassword = new JPasswordField();
        estilizarCampo(txtConfirmarPassword);
        centro.add(campoConEtiqueta(ICONO_CANDADO, "Confirmar contraseña:", txtConfirmarPassword));
        centro.add(Box.createVerticalGlue());

        panel.add(centro, BorderLayout.CENTER);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        botones.setOpaque(false);
        botones.setBorder(new EmptyBorder(20, 0, 0, 0));
        btnVolverPaso1 = UiFactory.secondaryButton("Atrás");
        btnCambiarPassword = UiFactory.primaryButton("Guardar");
        botones.add(btnVolverPaso1);
        botones.add(btnCambiarPassword);
        panel.add(botones, BorderLayout.SOUTH);

        fijarAnchoContenido(panel);
        return panel;
    }

    /** Fija un ancho constante para que el diálogo no cambie de ancho entre pasos,
     *  dejando que la altura se calcule según el contenido real de cada paso. */
    private void fijarAnchoContenido(JPanel panel) {
        int alto = panel.getPreferredSize().height;
        panel.setPreferredSize(new Dimension(ANCHO_CONTENIDO, alto));
    }

    private void mostrarPanel(JPanel panel) {
        panelContenedor.removeAll();
        panelContenedor.add(panel, BorderLayout.CENTER);
        panelContenedor.revalidate();
        pack();
        setLocationRelativeTo(getOwner());
    }

    public void mostrarPaso1() {
        mostrarPanel(paso1Panel);
    }

    public void mostrarPaso2(String pregunta) {
        lblPreguntaSeguridad.setText("<html>" + pregunta + "</html>");
        txtRespuesta.setText("");
        txtNuevaPassword.setText("");
        txtConfirmarPassword.setText("");
        mostrarPanel(paso2Panel);
    }

    // --- OVERLAY OSCURO / CIERRE ---

    private void crearOverlayOscuro(Window owner) {
        if (owner == null) {
            return;
        }
        overlay = new JWindow(owner);
        try {
            overlay.setBackground(new Color(0, 0, 0, 110));
        } catch (UnsupportedOperationException ex) {
            overlay = null;
            return;
        }
        Point loc = owner.getLocation();
        overlay.setBounds(loc.x, loc.y, owner.getWidth(), owner.getHeight());
        overlay.setVisible(true);
        overlay.toFront();
    }

    @Override
    public void dispose() {
        if (overlay != null) {
            overlay.dispose();
            overlay = null;
        }
        super.dispose();
    }

    // --- GETTERS ---
    public JTextField getTxtUsuario() { return txtUsuario; }
    public JButton getBtnBuscarUsuario() { return btnBuscarUsuario; }
    public JButton getBtnCancelarPaso1() { return btnCancelarPaso1; }

    public JTextField getTxtRespuesta() { return txtRespuesta; }
    public JPasswordField getTxtNuevaPassword() { return txtNuevaPassword; }
    public JPasswordField getTxtConfirmarPassword() { return txtConfirmarPassword; }
    public JButton getBtnCambiarPassword() { return btnCambiarPassword; }
    public JButton getBtnVolverPaso1() { return btnVolverPaso1; }
}
