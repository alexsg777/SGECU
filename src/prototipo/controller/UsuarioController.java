package prototipo.controller;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import prototipo.dao.UsuarioDAO;
import prototipo.model.Usuario;
import prototipo.util.TareasSegundoPlano;
import prototipo.view.ConfiguracionView;

public class UsuarioController {

    private final ConfiguracionView view;
    private final UsuarioDAO usuarioDao;

    private List<Usuario> listaUsuarios = new ArrayList<>();
    private int idUsuarioSeleccionado = -1;

    public UsuarioController(ConfiguracionView view) {
        this.view = view;
        this.usuarioDao = new UsuarioDAO();

        inicializarDatos();
        inicializarEventos();
    }

    private void inicializarDatos() {
        recargarListaDesdeBD();
    }

    private void inicializarEventos() {
        view.getBtnGuardar().addActionListener(e -> guardarUsuario());
        view.getBtnCancelar().addActionListener(e -> limpiarCampos());
        view.getBtnEliminar().addActionListener(e -> eliminarUsuario());

        view.getTablaUsuarios().addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                seleccionarFilaUsuario();
            }
        });

        view.getTxtBuscar().getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { filtrarUsuarios(); }
            @Override
            public void removeUpdate(DocumentEvent e) { filtrarUsuarios(); }
            @Override
            public void changedUpdate(DocumentEvent e) { filtrarUsuarios(); }
        });
    }

    private void guardarUsuario() {
        String username = view.getTxtUsername().getText().trim();
        String nombre = view.getTxtNombre().getText().trim();
        String paterno = view.getTxtApellidoPaterno().getText().trim();
        String materno = view.getTxtApellidoMaterno().getText().trim();
        String correo = view.getTxtCorreo().getText().trim();
        
        // Extracción desde JPasswordField
        String password = new String(view.getTxtContrasena().getPassword()).trim();
        String preguntaSeguridad = view.getTxtPreguntaSeguridad().getText().trim();
        String respuestaSeguridad = new String(view.getTxtRespuestaSeguridad().getPassword()).trim();
        
        Object rolSeleccionado = view.getCmbRol().getSelectedItem();
        String rol = (rolSeleccionado != null) ? rolSeleccionado.toString() : "USUARIO";
        boolean estado = view.getCmbEstado().getSelectedItem().toString().equalsIgnoreCase("Activo");

        // Validación estricta: TODOS los campos son obligatorios
        if (username.isEmpty()) {
            JOptionPane.showMessageDialog(view, "El campo 'Nombre de Usuario (Login ID)' es obligatorio.");
            view.getTxtUsername().requestFocus();
            return;
        }
        if (nombre.isEmpty()) {
            JOptionPane.showMessageDialog(view, "El campo 'Nombre(s)' es obligatorio.");
            view.getTxtNombre().requestFocus();
            return;
        }
        if (paterno.isEmpty()) {
            JOptionPane.showMessageDialog(view, "El campo 'Apellido Paterno' es obligatorio.");
            view.getTxtApellidoPaterno().requestFocus();
            return;
        }
        if (materno.isEmpty()) {
            JOptionPane.showMessageDialog(view, "El campo 'Apellido Materno' es obligatorio.");
            view.getTxtApellidoMaterno().requestFocus();
            return;
        }
        if (correo.isEmpty()) {
            JOptionPane.showMessageDialog(view, "El campo 'Correo Electrónico Institucional' es obligatorio.");
            view.getTxtCorreo().requestFocus();
            return;
        }
        if (idUsuarioSeleccionado == -1 && password.isEmpty()) {
            JOptionPane.showMessageDialog(view, "El campo 'Contraseña de Acceso' es obligatorio.");
            view.getTxtContrasena().requestFocus();
            return;
        }
        if (preguntaSeguridad.isEmpty()) {
            JOptionPane.showMessageDialog(view, "El campo 'Pregunta de Seguridad' es obligatorio.");
            view.getTxtPreguntaSeguridad().requestFocus();
            return;
        }
        if (respuestaSeguridad.isEmpty()) {
            JOptionPane.showMessageDialog(view, "El campo 'Respuesta de Seguridad' es obligatorio.");
            view.getTxtRespuestaSeguridad().requestFocus();
            return;
        }

        // Validación previa para diferenciar si el duplicado es el nombre de usuario o el correo
        int idActual = (idUsuarioSeleccionado != -1) ? idUsuarioSeleccionado : 0;

        if (usuarioDao.existeNombreUsuario(username, idActual)) {
            JOptionPane.showMessageDialog(view, "Error: El nombre de usuario '" + username + "' ya está registrado en el sistema.");
            view.getTxtUsername().requestFocus();
            return;
        }

        if (usuarioDao.existeCorreo(correo, idActual)) {
            JOptionPane.showMessageDialog(view, "Error: El correo electrónico '" + correo + "' ya pertenece a otro usuario.");
            view.getTxtCorreo().requestFocus();
            return;
        }

        Usuario u = new Usuario(
                idActual,
                username,
                nombre,
                paterno,
                materno,
                correo,
                preguntaSeguridad,
                respuestaSeguridad,
                rol,
                estado
        );

        if (idUsuarioSeleccionado == -1) {
            if (usuarioDao.insertar(u, password)) {
                JOptionPane.showMessageDialog(view, "Usuario registrado con éxito.");
                limpiarCampos();
                recargarListaDesdeBD();
            } else {
                JOptionPane.showMessageDialog(view, "Error: No se pudo registrar el usuario en la base de datos.");
            }
        } else {
            if (usuarioDao.actualizar(u, password)) {
                JOptionPane.showMessageDialog(view, "Datos de usuario actualizados correctamente.");
                limpiarCampos();
                recargarListaDesdeBD();
            } else {
                JOptionPane.showMessageDialog(view, "Error: No se pudieron guardar los cambios.");
            }
        }
    }

    private void eliminarUsuario() {
        if (idUsuarioSeleccionado == -1) {
            JOptionPane.showMessageDialog(view, "Por favor, seleccione un usuario de la tabla para eliminar.");
            return;
        }

        String username = view.getTxtUsername().getText();
        int resp = JOptionPane.showConfirmDialog(
                view,
                "¿Está seguro de que desea eliminar permanentemente al usuario '" + username + "'?",
                "Confirmar Eliminación",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (resp == JOptionPane.YES_OPTION) {
            if (usuarioDao.eliminar(idUsuarioSeleccionado)) {
                JOptionPane.showMessageDialog(view, "Usuario removido del sistema de forma correcta.");
                limpiarCampos();
                recargarListaDesdeBD();
            } else {
                JOptionPane.showMessageDialog(view, "Error: No se pudo eliminar el registro de la base de datos.");
            }
        }
    }

    private void seleccionarFilaUsuario() {
        int fila = view.getTablaUsuarios().getSelectedRow();
        if (fila >= 0) {
            String usernameTabla = view.getTablaUsuarios().getValueAt(fila, 0).toString();

            Usuario seleccionado = listaUsuarios.stream()
                    .filter(u -> u.nombreUsuario().equalsIgnoreCase(usernameTabla))
                    .findFirst()
                    .orElse(null);

            if (seleccionado != null) {
                idUsuarioSeleccionado = seleccionado.idUsuario();

                view.getTxtUsername().setText(seleccionado.nombreUsuario());
                view.getTxtUsername().setEditable(true);
                view.getTxtNombre().setText(seleccionado.nombre());
                view.getTxtApellidoPaterno().setText(seleccionado.apellidoPaterno());
                view.getTxtApellidoMaterno().setText(seleccionado.apellidoMaterno());
                view.getTxtCorreo().setText(seleccionado.correo());
                view.getTxtContrasena().setText("");

                view.getTxtPreguntaSeguridad().setText(seleccionado.preguntaSeguridad() != null ? seleccionado.preguntaSeguridad() : "");
                view.getTxtRespuestaSeguridad().setText(seleccionado.respuestaSeguridad() != null ? seleccionado.respuestaSeguridad() : "");

                // Selección segura del combo de Rol buscando coincidencia ignorando mayúsculas/minúsculas
                seleccionarRolEnCombo(seleccionado.rol());
                view.getCmbEstado().setSelectedItem(seleccionado.estado() ? "Activo" : "Inactivo");
            }
        }
    }

    private void seleccionarRolEnCombo(String rolBuscado) {
        if (rolBuscado == null) return;
        for (int i = 0; i < view.getCmbRol().getItemCount(); i++) {
            String item = view.getCmbRol().getItemAt(i);
            if (item != null && item.equalsIgnoreCase(rolBuscado.trim())) {
                view.getCmbRol().setSelectedIndex(i);
                return;
            }
        }
    }

    private void limpiarCampos() {
        idUsuarioSeleccionado = -1;
        view.getTxtUsername().setText("");
        view.getTxtUsername().setEditable(true);
        view.getTxtNombre().setText("");
        view.getTxtApellidoPaterno().setText("");
        view.getTxtApellidoMaterno().setText("");
        view.getTxtCorreo().setText("");
        view.getTxtContrasena().setText("");
        view.getTxtPreguntaSeguridad().setText("");
        view.getTxtRespuestaSeguridad().setText("");
        view.getCmbRol().setSelectedIndex(0);
        view.getCmbEstado().setSelectedIndex(0);
        view.getTablaUsuarios().clearSelection();
    }

    private void filtrarUsuarios() {
        String query = view.getTxtBuscar().getText().trim().toLowerCase();
        DefaultTableModel modelTabla = view.getModeloTabla();
        modelTabla.setRowCount(0);

        boolean esPlaceholder = query.isEmpty() || query.equals("buscar usuario...");

        for (Usuario u : listaUsuarios) {
            String nombreCompleto = (u.nombre() + " " + u.apellidoPaterno()).toLowerCase();

            if (esPlaceholder || u.nombreUsuario().toLowerCase().contains(query) || nombreCompleto.contains(query) || u.rol().toLowerCase().contains(query)) {
                modelTabla.addRow(new Object[]{
                    u.nombreUsuario(),
                    u.nombre() + " " + u.apellidoPaterno(),
                    u.rol(),
                    u.estado() ? "Activo" : "Inactivo"
                });
            }
        }
    }

    private void recargarListaDesdeBD() {
        TareasSegundoPlano.ejecutar(
                usuarioDao::listar,
                lista -> {
                    listaUsuarios = lista;
                    filtrarUsuarios();
                },
                error -> {
                    error.printStackTrace();
                    JOptionPane.showMessageDialog(
                            view,
                            "No se pudo cargar la lista de usuarios.",
                            "Error",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
        );
    }
}