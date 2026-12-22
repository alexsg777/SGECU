package prototipo.controller;

import prototipo.dao.UsuarioDAO;
import prototipo.util.TareasSegundoPlano;
import prototipo.view.RecuperarPasswordView;
import prototipo.view.SuccessDialog;
import prototipo.view.WarningDialog;

public class RecuperarPasswordController {

    private enum ResultadoCambio {
        OK,
        RESPUESTA_INCORRECTA,
        FALLO_ACTUALIZACION
    }

    private final RecuperarPasswordView view;
    private final UsuarioDAO usuarioDao;
    private String usuarioEnRecuperacion;

    public RecuperarPasswordController(RecuperarPasswordView view) {
        this.view = view;
        this.usuarioDao = new UsuarioDAO();

        inicializarEventos();
    }

    private void inicializarEventos() {
        // Paso 1
        view.getBtnBuscarUsuario().addActionListener(e -> buscarPreguntaUsuario());
        view.getBtnCancelarPaso1().addActionListener(e -> view.dispose());

        // Paso 2
        view.getBtnVolverPaso1().addActionListener(e -> {
            usuarioEnRecuperacion = null;
            view.mostrarPaso1();
        });
        view.getBtnCambiarPassword().addActionListener(e -> procesarCambioPassword());
    }

    private void buscarPreguntaUsuario() {
        String username = view.getTxtUsuario().getText().trim();

        if (username.isEmpty()) {
            WarningDialog.mostrar(view, "Por favor, ingrese su nombre de usuario.", "/prototipo/view/icon_campo_requerido.gif");
            view.getTxtUsuario().requestFocus();
            return;
        }

        TareasSegundoPlano.ejecutar(
                () -> usuarioDao.obtenerPreguntaSeguridad(username),
                pregunta -> {
                    if (pregunta == null || pregunta.trim().isEmpty()) {
                        WarningDialog.mostrar(
                                view,
                                "El usuario no existe o se encuentra inactivo.",
                                "/prototipo/view/icon_usuario_no_encontrado.gif"
                        );
                        return;
                    }

                    this.usuarioEnRecuperacion = username;
                    view.mostrarPaso2(pregunta);
                },
                error -> {
                    error.printStackTrace();
                    WarningDialog.mostrar(
                            view,
                            "No se pudo consultar la pregunta de seguridad. Verifique la conexión con la base de datos."
                    );
                }
        );
    }

    private void procesarCambioPassword() {
        String respuesta = view.getTxtRespuesta().getText().trim();
        String nuevaPass = new String(view.getTxtNuevaPassword().getPassword()).trim();
        String confirmarPass = new String(view.getTxtConfirmarPassword().getPassword()).trim();

        if (respuesta.isEmpty()) {
            WarningDialog.mostrar(view, "Por favor, ingrese la respuesta a su pregunta de seguridad.", "/prototipo/view/icon_campo_requerido.gif");
            view.getTxtRespuesta().requestFocus();
            return;
        }

        if (nuevaPass.isEmpty()) {
            WarningDialog.mostrar(view, "Por favor, ingrese la nueva contraseña.", "/prototipo/view/icon_campo_requerido.gif");
            view.getTxtNuevaPassword().requestFocus();
            return;
        }

        if (!nuevaPass.equals(confirmarPass)) {
            WarningDialog.mostrar(view, "Las contraseñas ingresadas no coinciden.", "/prototipo/view/icon_alto.gif");
            view.getTxtConfirmarPassword().requestFocus();
            return;
        }

        String usuario = usuarioEnRecuperacion;
        if (usuario == null || usuario.isBlank()) {
            WarningDialog.mostrar(view, "La sesión de recuperación no es válida. Intente nuevamente.");
            view.mostrarPaso1();
            return;
        }

        TareasSegundoPlano.ejecutar(
                () -> {
                    if (!usuarioDao.verificarRespuestaSeguridad(usuario, respuesta)) {
                        return ResultadoCambio.RESPUESTA_INCORRECTA;
                    }
                    return usuarioDao.actualizarContrasenaPorUsuario(usuario, nuevaPass)
                            ? ResultadoCambio.OK
                            : ResultadoCambio.FALLO_ACTUALIZACION;
                },
                resultado -> {
                    switch (resultado) {
                        case OK -> {
                            SuccessDialog.mostrar(
                                    view,
                                    "¡Contraseña actualizada con éxito! Ya puede iniciar sesión con sus nuevas credenciales.",
                                    "/prototipo/view/icon_password_actualizada.gif"
                            );
                            view.dispose();
                        }
                        case RESPUESTA_INCORRECTA -> {
                            WarningDialog.mostrar(
                                    view,
                                    "La respuesta a la pregunta de seguridad es incorrecta.",
                                    "/prototipo/view/icon_usuario_no_encontrado.gif"
                            );
                            view.getTxtRespuesta().requestFocus();
                        }
                        case FALLO_ACTUALIZACION -> WarningDialog.mostrar(
                                view,
                                "Error: No se pudo actualizar la contraseña en la base de datos."
                        );
                    }
                },
                error -> {
                    error.printStackTrace();
                    WarningDialog.mostrar(
                            view,
                            "No se pudo completar la actualización. Verifique la conexión con la base de datos."
                    );
                }
        );
    }
}
