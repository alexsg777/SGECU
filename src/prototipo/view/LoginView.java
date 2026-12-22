package prototipo.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.RenderingHints;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

public class LoginView extends JFrame {

    private final JButton loginButton;
    private final JButton exitButton;
    private final JButton forgotPasswordButton;
    private final JTextField userField;
    private final JPasswordField passwordField;
    private final Color verdeCorporativo = new Color(0, 150, 64);

    public LoginView() {
        setTitle("Gestión de Eventos - Acceso");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setMinimumSize(new Dimension(900, 680));
        setResizable(true);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                int w = getWidth();
                int h = getHeight();
                GradientPaint gp = new GradientPaint(0, 0, Color.BLACK, 0, h, verdeCorporativo);
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, w, h);
            }
        };
        root.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));
        setContentPane(root);

        JPanel stack = new JPanel();
        stack.setOpaque(false);
        stack.setLayout(new BoxLayout(stack, BoxLayout.Y_AXIS));

        String brandText = "<html><div style='text-align:center; color:white;'><b>UNIVERSIDAD TECNOLÓGICA DE LA REGIÓN NORTE DE GUERRERO</b></div></html>";
        JLabel brand = new JLabel(brandText);
        brand.setFont(new Font(UiTheme.FONT_FAMILY, Font.BOLD, 16));
        brand.setForeground(Color.WHITE);
        brand.setAlignmentX(CENTER_ALIGNMENT);
        stack.add(brand);
        stack.add(Box.createVerticalStrut(24));

        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(Color.WHITE);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 40, 40);
                g2d.setColor(UiTheme.BORDER);
                g2d.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 40, 40);
                g2d.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(28, 28, 22, 28));
        card.setMaximumSize(new Dimension(430, 580));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        JLabel icon = new JLabel();
        ImageIcon iconoEscalado = UiFactory.iconoEscalado("/prototipo/view/user.png", 140);
        if (iconoEscalado != null) {
            icon.setIcon(iconoEscalado);
        } else {
            icon.setText("UT");
            icon.setOpaque(true);
            icon.setForeground(Color.WHITE);
            icon.setBackground(UiTheme.PRIMARY_DARK);
            icon.setHorizontalAlignment(SwingConstants.CENTER);
            icon.setFont(new Font(UiTheme.FONT_FAMILY, Font.BOLD, 48));
        }
        icon.setPreferredSize(new Dimension(140, 140));
        icon.setMaximumSize(new Dimension(140, 140));
        icon.setAlignmentX(CENTER_ALIGNMENT);
        card.add(icon);
        card.add(Box.createVerticalStrut(20));

        JLabel title = UiFactory.title("Gestión de Eventos");
        title.setAlignmentX(CENTER_ALIGNMENT);
        card.add(title);

        JLabel subtitle = UiFactory.subtitle("Acceso administrativo de la Universidad");
        subtitle.setAlignmentX(CENTER_ALIGNMENT);
        card.add(subtitle);
        card.add(Box.createVerticalStrut(24));

        userField = UiFactory.textField("");
        userField.setBorder(BorderFactory.createEmptyBorder(0, 4, 0, 10));
        userField.setOpaque(false);
        userField.setBackground(Color.WHITE);

        JLabel iconoUsuario = crearIconoCampo("/prototipo/view/icon_user.png", "👤");

        JPanel userContainer = new JPanel(new BorderLayout());
        userContainer.setOpaque(false);
        userContainer.setBorder(new BordeRedondeado(UiTheme.BORDER, 15));
        userContainer.add(iconoUsuario, BorderLayout.WEST);
        userContainer.add(userField, BorderLayout.CENTER);
        userContainer.setAlignmentX(CENTER_ALIGNMENT);
        userContainer.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        card.add(UiFactory.fieldBlock("Nombre de Usuario", userContainer));
        card.add(Box.createVerticalStrut(12));

        passwordField = new JPasswordField("");
        passwordField.setFont(UiTheme.BASE);
        passwordField.setForeground(UiTheme.MUTED);
        passwordField.setOpaque(false);
        passwordField.setBorder(BorderFactory.createEmptyBorder(0, 4, 0, 10));

        JLabel iconoCandado = crearIconoCampo("/prototipo/view/icon_lock.png", "🔒");
        JButton btnOjo = crearBotonOjo(passwordField);

        JPanel passwordContainer = new JPanel(new BorderLayout());
        passwordContainer.setOpaque(false);
        passwordContainer.setBorder(new BordeRedondeado(UiTheme.BORDER, 15));
        passwordContainer.add(iconoCandado, BorderLayout.WEST);
        passwordContainer.add(passwordField, BorderLayout.CENTER);
        passwordContainer.add(btnOjo, BorderLayout.EAST);
        passwordContainer.setAlignmentX(CENTER_ALIGNMENT);
        passwordContainer.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        card.add(UiFactory.fieldBlock("Contraseña", passwordContainer));
        card.add(Box.createVerticalStrut(6));

        // Botón "¿Olvidó su contraseña?"
        forgotPasswordButton = new JButton("¿Olvidó su contraseña?");
        forgotPasswordButton.setFont(UiTheme.SMALL);
        forgotPasswordButton.setForeground(UiTheme.PRIMARY_DARK);
        forgotPasswordButton.setOpaque(false);
        forgotPasswordButton.setContentAreaFilled(false);
        forgotPasswordButton.setBorderPainted(false);
        forgotPasswordButton.setFocusPainted(false);
        forgotPasswordButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        forgotPasswordButton.setAlignmentX(RIGHT_ALIGNMENT);

        JPanel forgotPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        forgotPanel.setOpaque(false);
        forgotPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 25));
        forgotPanel.add(forgotPasswordButton);

        card.add(forgotPanel);
        card.add(Box.createVerticalStrut(18));

        loginButton = new JButton("Iniciar Sesión") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(getBackground());
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
                g2d.dispose();
                super.paintComponent(g);
            }
        };
        loginButton.setFont(UiTheme.BASE);
        loginButton.setBackground(Color.BLACK);
        loginButton.setForeground(Color.WHITE);
        loginButton.setOpaque(false);
        loginButton.setContentAreaFilled(false);
        loginButton.setBorderPainted(false);
        loginButton.setBorder(new BordeRedondeado(Color.BLACK, 15));
        loginButton.setAlignmentX(CENTER_ALIGNMENT);
        loginButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        loginButton.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) { loginButton.setBackground(verdeCorporativo); }
            @Override
            public void mouseExited(java.awt.event.MouseEvent evt) { loginButton.setBackground(Color.BLACK); }
        });
        card.add(loginButton);
        card.add(Box.createVerticalStrut(10));

        exitButton = new JButton("Salir del Sistema") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(getBackground());
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
                g2d.dispose();
                super.paintComponent(g);
            }
        };
        exitButton.setFont(UiTheme.BASE);
        exitButton.setBackground(Color.WHITE);
        exitButton.setForeground(Color.BLACK);
        exitButton.setOpaque(false);
        exitButton.setContentAreaFilled(false);
        exitButton.setBorderPainted(true);
        exitButton.setBorder(new BordeRedondeado(UiTheme.BORDER, 15));
        exitButton.setAlignmentX(CENTER_ALIGNMENT);
        exitButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        exitButton.setIconTextGap(8);

        ImageIcon iconoSalirNegro = UiFactory.tintedIcon("/prototipo/view/icon_exit.png", Color.BLACK, 20);
        ImageIcon iconoSalirBlanco = UiFactory.tintedIcon("/prototipo/view/icon_exit.png", Color.WHITE, 20);
        if (iconoSalirNegro != null) {
            exitButton.setIcon(iconoSalirNegro);
        }

        exitButton.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                exitButton.setBackground(verdeCorporativo);
                exitButton.setForeground(Color.WHITE);
                if (iconoSalirBlanco != null) {
                    exitButton.setIcon(iconoSalirBlanco);
                }
            }
            @Override
            public void mouseExited(java.awt.event.MouseEvent evt) {
                exitButton.setBackground(Color.WHITE);
                exitButton.setForeground(Color.BLACK);
                if (iconoSalirNegro != null) {
                    exitButton.setIcon(iconoSalirNegro);
                }
            }
        });
        card.add(exitButton);
        card.add(Box.createVerticalStrut(18));

        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, UiTheme.BORDER));
        footer.add(UiFactory.subtitle("Conexión segura SSL"), BorderLayout.WEST);
        footer.add(UiFactory.subtitle("Versión 2.4.0"), BorderLayout.EAST);
        card.add(footer);

        stack.add(card);
        stack.add(Box.createVerticalStrut(20));

        JPanel legal = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
        legal.setOpaque(false);
        legal.add(UiFactory.subtitle("Al acceder al sistema, usted acepta las políticas institucionales vigentes."));
        stack.add(legal);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0; gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.CENTER;
        root.add(stack, gbc);

        this.getRootPane().setDefaultButton(loginButton);
    }

    public JTextField getUserField() { return userField; }
    public JPasswordField getPasswordField() { return passwordField; }

    public void onLogin(ActionListener listener) {
        loginButton.addActionListener(listener);
    }

    public void onExit(ActionListener listener) {
        exitButton.addActionListener(listener);
    }

    public void onForgotPassword(ActionListener listener) {
        forgotPasswordButton.addActionListener(listener);
    }

    public void onWindowClose(ActionListener listener) {
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                listener.actionPerformed(null);
            }
        });
    }

    /** Muestra el aviso de credenciales inválidas; el conteo lo gestiona el controlador. */
    public void mostrarIntentoFallido(int intentosRestantes) {
        WarningDialog.mostrar(
                this,
                "Usuario o contraseña incorrectos.<br>Le quedan " + intentosRestantes + " intento(s).",
                "/prototipo/view/icon_usuario_no_encontrado.gif"
        );
    }
    private JLabel crearIconoCampo(String ruta, String textoRespaldo) {
        ImageIcon icono = cargarIcono(ruta, 16);
        JLabel lbl = new JLabel();
        lbl.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 4));
        if (icono != null) {
            lbl.setIcon(icono);
        } else {
            lbl.setText(textoRespaldo);
            lbl.setFont(new Font(UiTheme.FONT_FAMILY, Font.PLAIN, 14));
        }
        return lbl;
    }

    private JButton crearBotonOjo(JPasswordField campo) {
        ImageIcon iconoOjoAbierto = cargarIcono("/prototipo/view/eye.png", 18);
        ImageIcon iconoOjoTachado = cargarIcono("/prototipo/view/eye_crossed.png", 18);

        JButton boton = new JButton();
        boton.setBorderPainted(false);
        boton.setContentAreaFilled(false);
        boton.setFocusPainted(false);
        boton.setOpaque(false);

        if (iconoOjoTachado != null) {
            boton.setIcon(iconoOjoTachado);
        } else {
            boton.setText("👁");
        }

        boton.addActionListener(e -> {
            boolean estabaOculta = campo.getEchoChar() != (char) 0;
            if (estabaOculta) {
                campo.setEchoChar((char) 0);
                if (iconoOjoAbierto != null) {
                    boton.setIcon(iconoOjoAbierto);
                } else {
                    boton.setText("👁‍🗨");
                }
            } else {
                campo.setEchoChar('•');
                if (iconoOjoTachado != null) {
                    boton.setIcon(iconoOjoTachado);
                } else {
                    boton.setText("👁");
                }
            }
        });

        return boton;
    }

    private ImageIcon cargarIcono(String ruta, int tamano) {
        return UiFactory.iconoEscalado(ruta, tamano);
    }

    class BordeRedondeado extends javax.swing.border.AbstractBorder {
        private final Color color;
        private final int radio;

        public BordeRedondeado(Color color, int radio) {
            this.color = color;
            this.radio = radio;
        }

        @Override
        public void paintBorder(java.awt.Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2d.setColor(color);
            g2d.drawRoundRect(x, y, width - 1, height - 1, radio, radio);
            g2d.dispose();
        }

        @Override
        public java.awt.Insets getBorderInsets(java.awt.Component c) {
            return new java.awt.Insets(8, 12, 8, 12);
        }

        @Override
        public java.awt.Insets getBorderInsets(java.awt.Component c, java.awt.Insets insets) {
            insets.left = 12; insets.top = 8; insets.right = 12; insets.bottom = 8;
            return insets;
        }
    }
}