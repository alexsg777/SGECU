package prototipo.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Point;
import java.awt.Window;
import java.awt.geom.RoundRectangle2D;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextPane;
import javax.swing.JWindow;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;
import javax.swing.text.StyledDocument;

public class SuccessDialog extends JDialog {

    private static final String GIF_POR_DEFECTO = "/prototipo/view/icon_guardado_exito.gif";

    private JWindow overlay;
    private final String rutaGif;

    public SuccessDialog(Window owner, String mensaje) {
        this(owner, mensaje, GIF_POR_DEFECTO);
    }

    public SuccessDialog(Window owner, String mensaje, String rutaGif) {
        super(owner, ModalityType.APPLICATION_MODAL);
        this.rutaGif = (rutaGif != null) ? rutaGif : GIF_POR_DEFECTO;
        setUndecorated(true);
        try {
            setBackground(new Color(0, 0, 0, 0));
        } catch (UnsupportedOperationException ignored) {
        }

        UiFactory.RoundedPanel tarjeta = new UiFactory.RoundedPanel(new BorderLayout(0, 0), UiTheme.RADIUS);
        tarjeta.setBackground(UiTheme.SURFACE);
        tarjeta.setBorder(UiTheme.roundedBorder(UiTheme.BORDER, UiTheme.RADIUS, 34, 34, 26, 34));

        JLabel iconoLabel = new JLabel(cargarGifAnimado(), SwingConstants.CENTER);
        iconoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Se usa JTextPane (no JLabel+HTML): el HTML simplificado que
        // soporta Swing no reajusta el texto contra su ancho real (se
        // corta a media palabra en vez de bajar de línea), sobre todo con
        // mensajes largos como una ruta de archivo. JTextPane sí reajusta
        // el salto de línea de forma confiable.
        int anchoTexto = 480;
        JTextPane tituloPane = new JTextPane();
        tituloPane.setText(mensaje.replace("<br>", "\n").replaceAll("<[^>]+>", ""));
        tituloPane.setEditable(false);
        tituloPane.setFocusable(false);
        tituloPane.setOpaque(false);
        tituloPane.setBorder(null);
        tituloPane.setFont(UiTheme.TITLE.deriveFont(22f));
        tituloPane.setForeground(UiTheme.TEXT);
        tituloPane.setAlignmentX(Component.CENTER_ALIGNMENT);

        StyledDocument doc = tituloPane.getStyledDocument();
        SimpleAttributeSet centrado = new SimpleAttributeSet();
        StyleConstants.setAlignment(centrado, StyleConstants.ALIGN_CENTER);
        doc.setParagraphAttributes(0, doc.getLength(), centrado, false);

        // Se fuerza el ancho y se mide la altura real que necesita el texto
        // ya reajustado a ese ancho, para que BoxLayout reserve el espacio
        // vertical correcto desde un inicio.
        tituloPane.setSize(anchoTexto, Short.MAX_VALUE);
        Dimension altoNecesario = tituloPane.getPreferredSize();
        Dimension tamanioTexto = new Dimension(anchoTexto, altoNecesario.height);
        tituloPane.setPreferredSize(tamanioTexto);
        tituloPane.setMaximumSize(tamanioTexto);
        tituloPane.setMinimumSize(tamanioTexto);

        JPanel centro = new JPanel();
        centro.setOpaque(false);
        centro.setLayout(new BoxLayout(centro, BoxLayout.Y_AXIS));
        centro.add(iconoLabel);
        centro.add(Box.createVerticalStrut(18));
        centro.add(tituloPane);

        JButton aceptarBtn = UiFactory.primaryButton("Aceptar");
        aceptarBtn.setPreferredSize(new Dimension(0, 48));
        aceptarBtn.addActionListener(e -> dispose());

        JPanel botonWrap = new JPanel(new BorderLayout());
        botonWrap.setOpaque(false);
        botonWrap.setBorder(UiTheme.padded(28, 0, 0, 0));
        botonWrap.add(aceptarBtn, BorderLayout.CENTER);

        tarjeta.add(centro, BorderLayout.CENTER);
        tarjeta.add(botonWrap, BorderLayout.SOUTH);

        setContentPane(tarjeta);
        getRootPane().setOpaque(false);

        // El ancho se mantiene fijo (bastante más amplio para dar espacio a
        // rutas de archivo largas con letra más grande), y la altura se
        // ajusta según el contenido: como tituloPane ya tiene medida su
        // altura real ajustada a un ancho fijo de 480px (ver más arriba),
        // pack() calcula cuántas líneas ocupará el mensaje y agranda la
        // ventana lo necesario para que se lea completo en vez de
        // recortarse.
        pack();

        addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                setShape(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), UiTheme.RADIUS, UiTheme.RADIUS));
            }
        });

        int anchoFinal = 600;
        int alturaFinal = Math.max(380, getHeight());
        // Límite de seguridad para que un mensaje extremadamente largo no
        // genere una ventana más alta que la pantalla del usuario.
        int alturaMaxima = (int) (java.awt.Toolkit.getDefaultToolkit().getScreenSize().height * 0.8);
        alturaFinal = Math.min(alturaFinal, alturaMaxima);
        setSize(anchoFinal, alturaFinal);
        setLocationRelativeTo(owner);

        getRootPane().registerKeyboardAction(
                e -> dispose(),
                javax.swing.KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_ESCAPE, 0),
                javax.swing.JComponent.WHEN_IN_FOCUSED_WINDOW
        );

        crearOverlayOscuro(owner);
    }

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

    private ImageIcon cargarGifAnimado() {
        URL url = getClass().getResource(rutaGif);
        if (url == null) {
            return new ImageIcon();
        }
        try (InputStream in = url.openStream()) {
            ByteArrayOutputStream buffer = new ByteArrayOutputStream();
            byte[] chunk = new byte[4096];
            int leidos;
            while ((leidos = in.read(chunk)) != -1) {
                buffer.write(chunk, 0, leidos);
            }
            return new ImageIcon(buffer.toByteArray());
        } catch (IOException ex) {
            System.err.println("Error al cargar el GIF de confirmación: " + ex.getMessage());
            return new ImageIcon(url);
        }
    }

    @Override
    public void dispose() {
        if (overlay != null) {
            overlay.dispose();
            overlay = null;
        }
        super.dispose();
    }

    public static void mostrar(Component parent, String mensaje) {
        Window owner = (parent instanceof Window)
                ? (Window) parent
                : SwingUtilities.getWindowAncestor(parent);
        SuccessDialog dialog = new SuccessDialog(owner, mensaje);
        dialog.setVisible(true);
    }

    public static void mostrar(Component parent, String mensaje, String rutaGif) {
        Window owner = (parent instanceof Window)
                ? (Window) parent
                : SwingUtilities.getWindowAncestor(parent);
        SuccessDialog dialog = new SuccessDialog(owner, mensaje, rutaGif);
        dialog.setVisible(true);
    }
}