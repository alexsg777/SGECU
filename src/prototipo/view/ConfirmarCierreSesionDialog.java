package prototipo.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridLayout;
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

public class ConfirmarCierreSesionDialog extends JDialog {

    private JWindow overlay;
    private boolean confirmado = false;

    public ConfirmarCierreSesionDialog(Window owner, String mensaje) {
        super(owner, ModalityType.APPLICATION_MODAL);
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

        int anchoTexto = 400;
        JTextPane tituloPane = new JTextPane();
        tituloPane.setText(mensaje.replace("<br>", "\n").replaceAll("<[^>]+>", ""));
        tituloPane.setEditable(false);
        tituloPane.setFocusable(false);
        tituloPane.setOpaque(false);
        tituloPane.setBorder(null);
        tituloPane.setFont(UiTheme.TITLE);
        tituloPane.setForeground(UiTheme.TEXT);
        tituloPane.setAlignmentX(Component.CENTER_ALIGNMENT);

        StyledDocument doc = tituloPane.getStyledDocument();
        SimpleAttributeSet centrado = new SimpleAttributeSet();
        StyleConstants.setAlignment(centrado, StyleConstants.ALIGN_CENTER);
        doc.setParagraphAttributes(0, doc.getLength(), centrado, false);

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

        JButton cancelarBtn = UiFactory.secondaryButton("Cancelar");
        cancelarBtn.setPreferredSize(new Dimension(0, 48));
        cancelarBtn.addActionListener(e -> {
            confirmado = false;
            dispose();
        });

        JButton cerrarSesionBtn = UiFactory.primaryButton("Cerrar Sesión");
        cerrarSesionBtn.setPreferredSize(new Dimension(0, 48));
        cerrarSesionBtn.addActionListener(e -> {
            confirmado = true;
            dispose();
        });

        JPanel botonWrap = new JPanel(new GridLayout(1, 2, 14, 0));
        botonWrap.setOpaque(false);
        botonWrap.setBorder(UiTheme.padded(28, 0, 0, 0));
        botonWrap.add(cancelarBtn);
        botonWrap.add(cerrarSesionBtn);

        tarjeta.add(centro, BorderLayout.CENTER);
        tarjeta.add(botonWrap, BorderLayout.SOUTH);

        setContentPane(tarjeta);
        getRootPane().setOpaque(false);

        pack();

        addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                setShape(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), UiTheme.RADIUS, UiTheme.RADIUS));
            }
        });

        int anchoFinal = 480;
        int alturaFinal = Math.max(360, getHeight());
        int alturaMaxima = (int) (java.awt.Toolkit.getDefaultToolkit().getScreenSize().height * 0.8);
        alturaFinal = Math.min(alturaFinal, alturaMaxima);
        setSize(anchoFinal, alturaFinal);
        setLocationRelativeTo(owner);

        getRootPane().registerKeyboardAction(
                e -> {
                    confirmado = false;
                    dispose();
                },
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
        URL url = getClass().getResource("/prototipo/view/cerrar_sesion.gif");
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
            System.err.println("Error al cargar el GIF de cierre de sesión: " + ex.getMessage());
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

    public static boolean confirmar(Component parent, String mensaje) {
        Window owner = (parent instanceof Window)
                ? (Window) parent
                : SwingUtilities.getWindowAncestor(parent);
        ConfirmarCierreSesionDialog dialog = new ConfirmarCierreSesionDialog(owner, mensaje);
        dialog.setVisible(true);
        return dialog.confirmado;
    }
}