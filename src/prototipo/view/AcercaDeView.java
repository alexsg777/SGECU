package prototipo.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;

public class AcercaDeView implements ContentView {

    private final JPanel root;

    public AcercaDeView() {
        root = new JPanel(new BorderLayout());
        root.setOpaque(false);
        root.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel cardMain = new JPanel();
        cardMain.setLayout(new BoxLayout(cardMain, BoxLayout.Y_AXIS));
        cardMain.setBackground(Color.WHITE);
        cardMain.setBorder(BorderFactory.createCompoundBorder(
                UiTheme.roundedBorder(UiTheme.BORDER, UiTheme.RADIUS, 1, 1, 1, 1),
                BorderFactory.createEmptyBorder(30, 40, 30, 40)
        ));

        JLabel icon = UiFactory.logo("/prototipo/view/user.png", 72, 72);
        icon.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel title = new JLabel(title());
        title.setFont(UiTheme.TITLE.deriveFont(Font.BOLD, 22f));
        title.setForeground(UiTheme.TEXT_PRIMARY);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel version = new JLabel("Versión 1.0.0 (Build 2026) •");
        version.setFont(UiTheme.BASE.deriveFont(Font.BOLD));
        version.setForeground(new Color(25, 135, 84));
        version.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel description = new JLabel(
            "<html><div style='text-align: center; width: 620px;'>"
            + "Plataforma integral diseñada para la automatización, control y calendarización "
            + "de actos cívicos, institucionales y asignación de programas educativos.<br>"
            + "Optimiza el registro de asistencia, expedición de reportes y difusión de notificaciones internas."
            + "</div></html>"
        );
        description.setFont(UiTheme.BASE);
        description.setForeground(UiTheme.TEXT_SECONDARY);
        description.setAlignmentX(Component.CENTER_ALIGNMENT);
        description.setHorizontalAlignment(SwingConstants.CENTER);

        JLabel lblSeccionEquipo = new JLabel("EQUIPO DE DESARROLLO");
        lblSeccionEquipo.setFont(UiTheme.SMALL_BOLD);
        lblSeccionEquipo.setForeground(UiTheme.TEXT_MUTED);
        lblSeccionEquipo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel panelEquipo = new JPanel(new GridLayout(1, 3, 15, 0));
        panelEquipo.setOpaque(false);
        panelEquipo.setMaximumSize(new Dimension(750, 110));

        panelEquipo.add(crearTarjetaIntegrante("ALEX SALMERON GUILLERMO", "Desarrollador / Líder", "TIID"));
        panelEquipo.add(crearTarjetaIntegrante("OLIVER EDWIN JUAREZ NAVA", "Desarrollador Backend", "TIID"));
        panelEquipo.add(crearTarjetaIntegrante("NADIA ABIGAIL LIMONTECO TECUAPA", "Diseñador UI/UX", "TIID"));

        JPanel panelInfoAcademica = new JPanel();
        panelInfoAcademica.setLayout(new BoxLayout(panelInfoAcademica, BoxLayout.Y_AXIS));
        panelInfoAcademica.setOpaque(false);
        panelInfoAcademica.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblUniversidad = new JLabel("UNIVERSIDAD TECNOLOGICA DE LA REGION NORTE DE GUERRERO");
        lblUniversidad.setFont(UiTheme.BASE.deriveFont(Font.BOLD));
        lblUniversidad.setForeground(UiTheme.TEXT_PRIMARY);
        lblUniversidad.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblCarrera = new JLabel("INGENIERIA EN TECNOLOGIAS DE LA INFORMACION E INNOVACION DIGITAL");
        lblCarrera.setFont(UiTheme.SMALL);
        lblCarrera.setForeground(UiTheme.TEXT_SECONDARY);
        lblCarrera.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblMateria = new JLabel("Proyecto Integrador");
        lblMateria.setFont(UiTheme.SMALL);
        lblMateria.setForeground(UiTheme.TEXT_MUTED);
        lblMateria.setAlignmentX(Component.CENTER_ALIGNMENT);

        panelInfoAcademica.add(lblUniversidad);
        panelInfoAcademica.add(Box.createVerticalStrut(3));
        panelInfoAcademica.add(lblCarrera);
        panelInfoAcademica.add(Box.createVerticalStrut(2));
        panelInfoAcademica.add(lblMateria);

        JLabel credits = new JLabel("<html><div style='text-align: center;'>© 2026 Sistema de Gestión de eventos universitarios • Todos los derechos reservados.</div></html>");
        credits.setFont(UiTheme.SMALL);
        credits.setForeground(UiTheme.TEXT_MUTED);
        credits.setAlignmentX(Component.CENTER_ALIGNMENT);
        credits.setHorizontalAlignment(SwingConstants.CENTER);

        cardMain.add(icon);
        cardMain.add(Box.createVerticalStrut(12));
        cardMain.add(title);
        cardMain.add(Box.createVerticalStrut(4));
        cardMain.add(version);
        cardMain.add(Box.createVerticalStrut(16));
        cardMain.add(description);

        cardMain.add(Box.createVerticalStrut(25));
        cardMain.add(lblSeccionEquipo);
        cardMain.add(Box.createVerticalStrut(10));
        cardMain.add(panelEquipo);

        cardMain.add(Box.createVerticalStrut(25));
        cardMain.add(panelInfoAcademica);

        cardMain.add(Box.createVerticalStrut(25));
        cardMain.add(credits);

        JScrollPane scroll = UiFactory.scroll(cardMain);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        root.add(scroll, BorderLayout.CENTER);
    }

    private JPanel crearTarjetaIntegrante(String nombre, String rol, String grupo) {
        JPanel card = UiFactory.card();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(3, 0, 0, 0, UiTheme.PRIMARY),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));

        JLabel lblNombre = new JLabel(nombre);
        lblNombre.setFont(UiTheme.SMALL_BOLD);
        lblNombre.setForeground(UiTheme.TEXT_PRIMARY);
        lblNombre.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblNombre.setHorizontalAlignment(SwingConstants.CENTER);

        JLabel lblRol = new JLabel(rol);
        lblRol.setFont(UiTheme.SMALL);
        lblRol.setForeground(UiTheme.PRIMARY);
        lblRol.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblGrupo = new JLabel("Grupo: " + grupo);
        lblGrupo.setFont(UiTheme.SMALL);
        lblGrupo.setForeground(UiTheme.TEXT_MUTED);
        lblGrupo.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.add(lblNombre);
        card.add(Box.createVerticalStrut(3));
        card.add(lblRol);
        card.add(Box.createVerticalStrut(2));
        card.add(lblGrupo);

        return card;
    }

    @Override
    public String title() {
        return "Sistema de Gestión de Eventos Universitarios";
    }

    @Override
    public String subtitle() {
        return "Información general y créditos del equipo de desarrollo.";
    }

    @Override
    public JComponent component() {
        return root;
    }
}