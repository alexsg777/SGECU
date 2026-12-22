package prototipo.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

public class ConfiguracionView extends BaseContentView {

    private JTextField txtBuscar;
    private JTextField txtUsername;
    private JTextField txtNombre;
    private JTextField txtApellidoPaterno;
    private JTextField txtApellidoMaterno;
    private JTextField txtCorreo;
    private JPasswordField txtContrasena;
    private JTextField txtPreguntaSeguridad;
    private JPasswordField txtRespuestaSeguridad; // Cambiado a JPasswordField
    private JComboBox<String> cmbRol;
    private JComboBox<String> cmbEstado;

    private JTable tablaUsuarios;
    private DefaultTableModel modeloTabla;

    private JButton btnGuardar;
    private JButton btnCancelar;
    private JButton btnEliminar;

    public ConfiguracionView() {
        super(
                "Configuración",
                "Administración de usuarios del sistema"
        );

        JPanel panelIzquierdo = UiFactory.section("Usuarios Registrados en el Sistema");
        panelIzquierdo.setLayout(new BorderLayout(0, 10));

        JPanel busquedaContainer = new JPanel(new BorderLayout());
        busquedaContainer.setOpaque(false);
        txtBuscar = UiFactory.textField("Buscar usuario...");
        busquedaContainer.add(txtBuscar, BorderLayout.CENTER);

        panelIzquierdo.add(busquedaContainer, BorderLayout.NORTH);

        String[] columnas = {"Usuario", "Nombre Completo", "Rol del Sistema", "Estado"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tablaUsuarios = new JTable(modeloTabla);
        UiFactory.estilarTabla(tablaUsuarios);

        tablaUsuarios.setSelectionBackground(new Color(225, 240, 255));
        tablaUsuarios.setSelectionForeground(new Color(15, 23, 42));

        JPanel contenedorTabla = new JPanel(new BorderLayout());
        contenedorTabla.setOpaque(false);
        contenedorTabla.add(UiFactory.scroll(tablaUsuarios), BorderLayout.CENTER);

        panelIzquierdo.add(contenedorTabla, BorderLayout.CENTER);

        JPanel panelDerecho = UiFactory.section("Datos del Perfil de Usuario");

        JPanel formGrid = new JPanel(new GridLayout(0, 1, 0, 10));
        formGrid.setOpaque(false);

        txtUsername = UiFactory.textField();
        txtNombre = UiFactory.textField();
        txtApellidoPaterno = UiFactory.textField();
        txtApellidoMaterno = UiFactory.textField();
        txtCorreo = UiFactory.textField();
        
        // Inicialización de campos enmascarados
        txtContrasena = new JPasswordField();
        txtPreguntaSeguridad = UiFactory.textField();
        txtRespuestaSeguridad = new JPasswordField();

        // Paneles que incluyen el botón del ojo (👁)
        JPanel panelContrasena = crearCampoConOjo(txtContrasena);
        JPanel panelRespuesta = crearCampoConOjo(txtRespuestaSeguridad);

        // Ajuste de valores para coincidir con la BD y evitar bugs de cambio de rol
        cmbRol = UiFactory.combo("ADMINISTRADOR", "USUARIO");
        cmbEstado = UiFactory.combo("Activo", "Inactivo");

        formGrid.add(UiFactory.fieldBlock("Nombre de usuario (Login ID)", txtUsername));
        formGrid.add(UiFactory.fieldBlock("Nombre(s)", txtNombre));
        formGrid.add(UiFactory.fieldBlock("Apellido Paterno", txtApellidoPaterno));
        formGrid.add(UiFactory.fieldBlock("Apellido Materno", txtApellidoMaterno));
        formGrid.add(UiFactory.fieldBlock("Correo Electrónico Institucional", txtCorreo));
        formGrid.add(UiFactory.fieldBlock("Contraseña de Acceso", panelContrasena));
        formGrid.add(UiFactory.fieldBlock("Pregunta de Seguridad (Personalizada)", txtPreguntaSeguridad));
        formGrid.add(UiFactory.fieldBlock("Respuesta de Seguridad", panelRespuesta));
        formGrid.add(UiFactory.fieldBlock("Rol asignado", cmbRol));
        formGrid.add(UiFactory.fieldBlock("Estado de cuenta", cmbEstado));

        // Scroll para evitar que el formulario se corte si la pantalla es pequeña
        JScrollPane scrollForm = UiFactory.scroll(formGrid);
        scrollForm.setBorder(null);
        scrollForm.setOpaque(false);
        scrollForm.getViewport().setOpaque(false);

        panelDerecho.add(scrollForm, BorderLayout.CENTER);

        btnGuardar = UiFactory.primaryButton("Guardar");
        btnCancelar = UiFactory.secondaryButton("Cancelar");
        btnEliminar = UiFactory.dangerButton("Eliminar");

        JPanel barraAcciones = UiFactory.buttonBar(btnGuardar, btnCancelar, btnEliminar);
        panelDerecho.add(barraAcciones, BorderLayout.SOUTH);

        body().add(UiFactory.twoColumns(panelIzquierdo, panelDerecho, 0.55));
    }

    private JPanel crearCampoConOjo(JPasswordField passField) {
    JPanel panel = new JPanel(new BorderLayout(5, 0));
    panel.setOpaque(false);

    JButton btnOjo = crearBotonOjo(passField);

    panel.add(passField, BorderLayout.CENTER);
    panel.add(btnOjo, BorderLayout.EAST);
    return panel;
}

private JButton crearBotonOjo(JPasswordField campo) {
    ImageIcon iconoOjoAbierto = cargarIcono("/prototipo/view/eye.png", 18);
    ImageIcon iconoOjoTachado = cargarIcono("/prototipo/view/eye_crossed.png", 18);

    JButton boton = new JButton();
    boton.setBorderPainted(false);
    boton.setContentAreaFilled(false);
    boton.setFocusPainted(false);
    boton.setOpaque(false);

    // Estado inicial: Oculto (se muestra ojo tachado o emoji)
    if (iconoOjoTachado != null) {
        boton.setIcon(iconoOjoTachado);
    } else {
        boton.setText("👁");
    }

    char echoDefault = campo.getEchoChar();

    boton.addActionListener(e -> {
        if (campo.getEchoChar() == (char) 0) {
            // Volver a ocultar
            campo.setEchoChar(echoDefault);
            if (iconoOjoTachado != null) {
                boton.setIcon(iconoOjoTachado);
            } else {
                boton.setText("👁");
            }
        } else {
            // Mostrar texto claro
            campo.setEchoChar((char) 0);
            if (iconoOjoAbierto != null) {
                boton.setIcon(iconoOjoAbierto);
            } else {
                boton.setText("🙈");
            }
        }
    });

    return boton;
}

private ImageIcon cargarIcono(String ruta, int tamanio) {
    try {
        java.net.URL imgURL = getClass().getResource(ruta);
        if (imgURL != null) {
            ImageIcon icon = new ImageIcon(imgURL);
            java.awt.Image img = icon.getImage().getScaledInstance(tamanio, tamanio, java.awt.Image.SCALE_SMOOTH);
            return new ImageIcon(img);
        }
    } catch (Exception e) {
        System.err.println("No se pudo cargar el icono: " + ruta);
    }
    return null;
}

    public JTextField getTxtBuscar() { return txtBuscar; }
    public JTextField getTxtUsername() { return txtUsername; }
    public JTextField getTxtNombre() { return txtNombre; }
    public JTextField getTxtApellidoPaterno() { return txtApellidoPaterno; }
    public JTextField getTxtApellidoMaterno() { return txtApellidoMaterno; }
    public JTextField getTxtCorreo() { return txtCorreo; }
    public JPasswordField getTxtContrasena() { return txtContrasena; }
    public JTextField getTxtPreguntaSeguridad() { return txtPreguntaSeguridad; }
    public JPasswordField getTxtRespuestaSeguridad() { return txtRespuestaSeguridad; }
    public JComboBox<String> getCmbRol() { return cmbRol; }
    public JComboBox<String> getCmbEstado() { return cmbEstado; }
    public JTable getTablaUsuarios() { return tablaUsuarios; }
    public DefaultTableModel getModeloTabla() { return modeloTabla; }
    public JButton getBtnGuardar() { return btnGuardar; }
    public JButton getBtnCancelar() { return btnCancelar; }
    public JButton getBtnEliminar() { return btnEliminar; }
}