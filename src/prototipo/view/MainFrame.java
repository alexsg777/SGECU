package prototipo.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.EnumMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import prototipo.controller.AppController;
import prototipo.controller.Screen;
import prototipo.model.Usuario;

public class MainFrame extends JFrame {

    private static final Color VERDE_CORPORATIVO = new Color(0, 150, 64);
    private static final int SIDEBAR_NAV_WIDTH = 268;

    private final AppController controller;
    private final Usuario usuario;
    private final boolean esAdmin;
    private final JPanel contentHost;
    private final JLabel breadcrumb;
    private final Map<Screen, JButton> navigationButtons = new EnumMap<>(Screen.class);

    public MainFrame(AppController controller, Usuario usuario, boolean esAdmin) {
        this.controller = controller;
        this.usuario = usuario;
        this.esAdmin = esAdmin;
        setTitle("Sistema de Gestión de Eventos Universitarios");

        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);

        setMinimumSize(new Dimension(1180, 720));
        setResizable(true);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UiTheme.BACKGROUND);
        setContentPane(root);

        root.add(sidebar(), BorderLayout.WEST);

        JPanel workspace = new JPanel(new BorderLayout());
        workspace.setOpaque(false);
        root.add(workspace, BorderLayout.CENTER);

        breadcrumb = UiFactory.subtitle("Sistema de Gestión / Panel Principal");
        workspace.add(header(), BorderLayout.NORTH);

        contentHost = new JPanel(new BorderLayout());
        contentHost.setOpaque(false);
        workspace.add(contentHost, BorderLayout.CENTER);
    }

    public void onWindowClose(ActionListener listener) {
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                listener.actionPerformed(null);
            }
        });
    }

    public void showView(Screen screen, ContentView view) {
        breadcrumb.setText("Sistema de Gestión / " + screen.label());
        navigationButtons.forEach((key, button) -> styleNavigationButton(button, key == screen));

        contentHost.removeAll();
        JScrollPane scroll = new JScrollPane(view.component());
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(UiTheme.BACKGROUND);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        contentHost.add(scroll, BorderLayout.CENTER);
        contentHost.revalidate();
        contentHost.repaint();
    }

    private JPanel header() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, UiTheme.BORDER));
        header.setPreferredSize(new Dimension(0, 50));
        header.add(breadcrumb, BorderLayout.WEST);
        breadcrumb.setBorder(BorderFactory.createEmptyBorder(0, 18, 0, 0));

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        actions.setOpaque(false);

        header.add(actions, BorderLayout.EAST);
        return header;
    }

    private JPanel sidebar() {
        JPanel sidebar = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                int w = getWidth();
                int h = getHeight();
                GradientPaint gp = new GradientPaint(0, 0, Color.BLACK, 0, h, VERDE_CORPORATIVO);
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, w, h);
                g2d.dispose();
                super.paintComponent(g);
            }
        };
        sidebar.setOpaque(false);
        sidebar.setPreferredSize(new Dimension(280, 0));
        sidebar.setBorder(BorderFactory.createEmptyBorder());

        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.setBorder(BorderFactory.createEmptyBorder(14, 6, 12, 6));

        JPanel brand = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        brand.setOpaque(false);

        JLabel logo = UiFactory.logo("/prototipo/view/user.png", 28, 28);
        brand.add(logo);

        JLabel name = new JLabel("<html><b>SGECU</b><br><span style='font-size:8px'>Sistema de Gestión de Eventos Universitarios</span></html>");
        name.setFont(UiTheme.SMALL);
        name.setForeground(Color.WHITE);
        brand.add(name);
        top.add(brand);
        top.add(Box.createVerticalStrut(18));

        // 1. PANEL PRINCIPAL
        addNav(top, Screen.DASHBOARD);

        // 2. GESTIÓN DE EVENTOS (Accesible para todos)
        addGroup(top, "Gestión de Eventos");
        addNav(top, Screen.EVENTOS);
        addNav(top, Screen.PROGRAMAS);
        addNav(top, Screen.CALENDARIO);

        // 3. DOCUMENTOS (Solo Administrador)
        if (esAdmin) {
            addGroup(top, "Documentos");
            addNav(top, Screen.REPORTES);
        }

        // 4. SISTEMA (Notificaciones para todos; Respaldo y Usuarios solo Admin)
        addGroup(top, "Sistema");
        addNav(top, Screen.NOTIFICACIONES);
        if (esAdmin) {
            addNav(top, Screen.RESPALDO);
            addNav(top, Screen.USUARIOS);
        }

        // 5. AYUDA (Accesible para todos)
        addGroup(top, "Ayuda");
        addNav(top, Screen.MANUAL_USUARIO);
        addNav(top, Screen.ACERCA_DE);

        // 6. SESIÓN (Accesible para todos)
        addGroup(top, "Sesión");
        addNav(top, Screen.SALIR);

        sidebar.add(top, BorderLayout.NORTH);

        // TARJETA DE USUARIO DINÁMICA
        JPanel user = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 10));
        user.setOpaque(false);
        user.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(255, 255, 255, 60)));

        String badgeText = esAdmin ? "AD" : "US";
        String rolTexto = esAdmin ? "Administrador" : "Usuario Estándar";
        String nombreUsuario = usuario != null ? usuario.nombreUsuario() : "Invitado";

        JLabel avatar = UiFactory.badge(badgeText);
        JLabel info = new JLabel(String.format("<html><b>%s</b><br><span style='font-size:8px'>%s</span></html>", nombreUsuario, rolTexto));
        info.setFont(UiTheme.SMALL);
        info.setForeground(Color.WHITE);
        user.add(avatar);
        user.add(info);
        sidebar.add(user, BorderLayout.SOUTH);

        return sidebar;
    }

    private void addGroup(JPanel container, String title) {
        JLabel label = UiFactory.sectionTitle(title);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        label.setForeground(new Color(255, 255, 255, 210));
        label.setFont(label.getFont().deriveFont(Font.BOLD, 13f));
        label.setBorder(BorderFactory.createEmptyBorder(14, 2, 6, 0));
        container.add(label);
    }

    private void addNav(JPanel container, Screen screen) {
        JButton button = UiFactory.roundedButton(screen.label(), UiTheme.RADIUS);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setFont(UiTheme.BASE);
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setMargin(new java.awt.Insets(6, 10, 6, 10));
        button.setMinimumSize(new Dimension(SIDEBAR_NAV_WIDTH, 36));
        button.setPreferredSize(new Dimension(SIDEBAR_NAV_WIDTH, 36));
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        String rutaIcono = null;
        switch (screen) {
            case SALIR:
                rutaIcono = "/prototipo/view/icon_exit.png";
                break;
            case DASHBOARD:
                rutaIcono = "/prototipo/view/icon_panel_principal.png";
                break;
            case EVENTOS:
                rutaIcono = "/prototipo/view/icon_eventos_nav.png";
                break;
            case PROGRAMAS:
                rutaIcono = "/prototipo/view/icon_programas_educativos.png";
                break;
            case CALENDARIO:
                rutaIcono = "/prototipo/view/icon_calendario_nav.png";
                break;
            case REPORTES:
                rutaIcono = "/prototipo/view/icon_reportes.png";
                break;
            case NOTIFICACIONES:
                rutaIcono = "/prototipo/view/icon_notificaciones.png";
                break;
            case RESPALDO:
                rutaIcono = "/prototipo/view/icon_respaldo_bd.png";
                break;
            case USUARIOS:
                rutaIcono = "/prototipo/view/icon_usuarios.png";
                break;
            case MANUAL_USUARIO:
                rutaIcono = "/prototipo/view/icon_manual_usuario.png";
                break;
            default:
                break;
        }

        if (rutaIcono != null) {
            ImageIcon icono = UiFactory.tintedIcon(rutaIcono, new Color(230, 235, 232), 20);
            if (icono != null) {
                button.setIcon(icono);
                button.setIconTextGap(8);
            }
        }

        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (navigationButtons.get(screen) != null && !isButtonSelected(button)) {
                    button.setBackground(new Color(255, 255, 255, 30));
                    button.setBorder(UiTheme.roundedBorder(new Color(255, 255, 255, 80), UiTheme.RADIUS, 8, 12, 8, 12));
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (!isButtonSelected(button)) {
                    styleNavigationButton(button, false);
                }
            }
        });

        button.addActionListener(event -> controller.navigate(screen));
        navigationButtons.put(screen, button);
        styleNavigationButton(button, false);
        container.add(button);
        container.add(Box.createVerticalStrut(4));
    }

    private boolean isButtonSelected(JButton button) {
        return button.getBackground().getAlpha() >= 60;
    }

    private void styleNavigationButton(JButton button, boolean selected) {
        if (selected) {
            button.setForeground(Color.WHITE);
            button.setFont(UiTheme.BASE.deriveFont(Font.BOLD));
            button.setBackground(new Color(255, 255, 255, 70));
            button.setBorder(UiTheme.roundedBorder(
                    new Color(255, 255, 255, 180),
                    UiTheme.RADIUS, 8, 12, 8, 12));
        } else {
            button.setForeground(new Color(230, 235, 232));
            button.setFont(UiTheme.BASE.deriveFont(Font.PLAIN));
            button.setBackground(new Color(255, 255, 255, 15));
            button.setBorder(UiTheme.roundedBorder(
                    new Color(255, 255, 255, 45),
                    UiTheme.RADIUS, 8, 12, 8, 12));
        }
    }
}