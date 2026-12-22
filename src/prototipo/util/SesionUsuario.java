
package prototipo.util;

import prototipo.model.Usuario;

public class SesionUsuario {

    private static Usuario usuario;

    public static void iniciarSesion(Usuario u) {
        usuario = u;
    }

    public static Usuario getUsuario() {
        return usuario;
    }

    public static void cerrarSesion() {
        usuario = null;
    }

    public static boolean haySesion() {
        return usuario != null;
    }

    // --- MÉTODOS DE CONTROL DE ROLES ---

    public static String getRol() {
        if (usuario == null || usuario.rol() == null) {
            return "";
        }
        return usuario.rol().trim().toUpperCase();
    }

    public static boolean esAdmin() {
        return haySesion() && (getRol().contains("ADMIN") || getRol().contains("ADMINISTRADOR"));
    }

    public static boolean esUsuarioStandard() {
        return haySesion() && (getRol().contains("USUARIO") || getRol().contains("USER"));
    }
}