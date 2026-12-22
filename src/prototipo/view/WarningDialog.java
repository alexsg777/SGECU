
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
import javax.swing.JWindow;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

public class WarningDialog extends JDialog {

    private static final String ICONO_POR_DEFECTO = "/prototipo/view/icon_advertencia.gif";

    private JWindow overlay;

    public WarningDialog(Window owner, String mensaje) {
        this(owner, mensaje, ICONO_POR_DEFECTO);
    }

    public WarningDialog(Window owner, String mensaje, String rutaIconoGif) {
        super(owner, ModalityType.APPLICATION_MODAL);
        setUndecorated(true);
        try {
            setBackground(new Color(0, 0, 0, 0));
        } catch (UnsupportedOperationException ignored) {
        }

        UiFactory.RoundedPanel tarjeta = new UiFactory.RoundedPanel(new BorderLayout(0, 0), UiTheme.RADIUS);
        tarjeta.setBackground(UiTheme.SURFACE);
        tarjeta.setBorder(UiTheme.roundedBorder(UiTheme.BORDER, UiTheme.RADIUS, 34, 34, 26, 34));

        JLabel iconoLabel = new JLabel(cargarGifAnimado(rutaIconoGif), SwingConstants.CENTER);
        iconoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel tituloLabel = new JLabel("<html><div style='text-align:center;'>" + mensaje + "</div></html>");
        tituloLabel.setFont(UiTheme.TITLE);
        tituloLabel.setForeground(UiTheme.TEXT);
        tituloLabel.setHorizontalAlignment(SwingConstants.CENTER);
        tituloLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel centro = new JPanel();
        centro.setOpaque(false);
        centro.setLayout(new BoxLayout(centro, BoxLayout.Y_AXIS));
        centro.add(iconoLabel);
        centro.add(Box.createVerticalStrut(18));
        centro.add(tituloLabel);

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

        addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                setShape(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), UiTheme.RADIUS, UiTheme.RADIUS));
            }
        });

        setSize(430, 340);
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

    private ImageIcon cargarGifAnimado(String rutaIconoGif) {
        URL url = getClass().getResource(rutaIconoGif);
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
            System.err.println("Error al cargar el GIF de advertencia: " + ex.getMessage());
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
        mostrar(parent, mensaje, ICONO_POR_DEFECTO);
    }

    public static void mostrar(Component parent, String mensaje, String rutaIconoGif) {
        Window owner = (parent instanceof Window)
                ? (Window) parent
                : SwingUtilities.getWindowAncestor(parent);
        WarningDialog dialog = new WarningDialog(owner, mensaje, rutaIconoGif);
        dialog.setVisible(true);
    }
}