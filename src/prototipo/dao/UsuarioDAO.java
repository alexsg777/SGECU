package prototipo.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import prototipo.database.Conexion;
import prototipo.model.Usuario;

public class UsuarioDAO {

    public Usuario iniciarSesion(String usuario, String contrasena) {
        String sql = """
            SELECT Id_Usuario, Nombre_Usuario, Nombre, Apellido_Paterno,
                   Apellido_Materno, Correo, Pregunta_Seguridad, Respuesta_Seguridad,
                   Rol, Estado
            FROM usuario
            WHERE Nombre_Usuario = ?
              AND Contrasena = ?
              AND Estado = 1
            """;

        try (Connection cn = Conexion.conectar();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, usuario);
            ps.setString(2, contrasena);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Usuario(
                            rs.getInt("Id_Usuario"),
                            rs.getString("Nombre_Usuario"),
                            rs.getString("Nombre"),
                            rs.getString("Apellido_Paterno"),
                            rs.getString("Apellido_Materno"),
                            rs.getString("Correo"),
                            rs.getString("Pregunta_Seguridad"),
                            rs.getString("Respuesta_Seguridad"),
                            rs.getString("Rol"),
                            rs.getBoolean("Estado")
                    );
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return null;
    }

    public List<Usuario> listar() {
        List<Usuario> lista = new ArrayList<>();
        String sql = """
            SELECT Id_Usuario, Nombre_Usuario, Nombre, Apellido_Paterno,
                   Apellido_Materno, Correo, Pregunta_Seguridad, Respuesta_Seguridad,
                   Rol, Estado
            FROM usuario
            ORDER BY Nombre_Usuario
            """;

        try (Connection cn = Conexion.conectar();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(new Usuario(
                        rs.getInt("Id_Usuario"),
                        rs.getString("Nombre_Usuario"),
                        rs.getString("Nombre"),
                        rs.getString("Apellido_Paterno"),
                        rs.getString("Apellido_Materno"),
                        rs.getString("Correo"),
                        rs.getString("Pregunta_Seguridad"),
                        rs.getString("Respuesta_Seguridad"),
                        rs.getString("Rol"),
                        rs.getBoolean("Estado")
                ));
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return lista;
    }

    public boolean insertar(Usuario usuario, String contrasena) {
        String sql = """
            INSERT INTO usuario (
                Nombre_Usuario, Nombre, Apellido_Paterno,
                Apellido_Materno, Correo, Pregunta_Seguridad, Respuesta_Seguridad,
                Contrasena, Rol, Estado
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;

        try (Connection cn = Conexion.conectar();
             PreparedStatement pst = cn.prepareStatement(sql)) {

            // Normalizar formato de Rol para la columna ENUM de MariaDB
            String rolValido = normalizarRol(usuario.rol());

            pst.setString(1, usuario.nombreUsuario());
            pst.setString(2, usuario.nombre());
            pst.setString(3, usuario.apellidoPaterno());
            pst.setString(4, usuario.apellidoMaterno());
            pst.setString(5, usuario.correo());
            pst.setString(6, usuario.preguntaSeguridad());
            pst.setString(7, usuario.respuestaSeguridad());
            pst.setString(8, contrasena);
            pst.setString(9, rolValido);
            pst.setBoolean(10, usuario.estado());

            return pst.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean actualizar(Usuario usuario, String contrasena) {
        boolean incluyePassword = contrasena != null && !contrasena.trim().isEmpty();

        String sql = incluyePassword ? """
            UPDATE usuario SET
                Nombre_Usuario = ?, Nombre = ?, Apellido_Paterno = ?, Apellido_Materno = ?,
                Correo = ?, Pregunta_Seguridad = ?, Respuesta_Seguridad = ?,
                Contrasena = ?, Rol = ?, Estado = ?
            WHERE Id_Usuario = ?
            """ : """
            UPDATE usuario SET
                Nombre_Usuario = ?, Nombre = ?, Apellido_Paterno = ?, Apellido_Materno = ?,
                Correo = ?, Pregunta_Seguridad = ?, Respuesta_Seguridad = ?,
                Rol = ?, Estado = ?
            WHERE Id_Usuario = ?
            """;

        try (Connection cn = Conexion.conectar();
             PreparedStatement pst = cn.prepareStatement(sql)) {

            // Normalizar formato de Rol para la columna ENUM de MariaDB
            String rolValido = normalizarRol(usuario.rol());

            int i = 1;
            pst.setString(i++, usuario.nombreUsuario());
            pst.setString(i++, usuario.nombre());
            pst.setString(i++, usuario.apellidoPaterno());
            pst.setString(i++, usuario.apellidoMaterno());
            pst.setString(i++, usuario.correo());
            pst.setString(i++, usuario.preguntaSeguridad());
            pst.setString(i++, usuario.respuestaSeguridad());
            if (incluyePassword) {
                pst.setString(i++, contrasena);
            }
            pst.setString(i++, rolValido);
            pst.setBoolean(i++, usuario.estado());
            pst.setInt(i, usuario.idUsuario());

            return pst.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean eliminar(int idUsuario) {
        String sql = "DELETE FROM usuario WHERE Id_Usuario = ?";
        try (Connection cn = Conexion.conectar();
             PreparedStatement pst = cn.prepareStatement(sql)) {

            pst.setInt(1, idUsuario);
            return pst.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // --- MÉTODOS PARA RECUPERACIÓN DE CONTRASEÑA ---

    public String obtenerPreguntaSeguridad(String nombreUsuario) {
        String sql = "SELECT Pregunta_Seguridad FROM usuario WHERE Nombre_Usuario = ? AND Estado = 1";
        try (Connection cn = Conexion.conectar();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, nombreUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("Pregunta_Seguridad");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean verificarRespuestaSeguridad(String nombreUsuario, String respuesta) {
        String sql = "SELECT COUNT(*) FROM usuario WHERE Nombre_Usuario = ? AND LOWER(Respuesta_Seguridad) = LOWER(?) AND Estado = 1";
        try (Connection cn = Conexion.conectar();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, nombreUsuario);
            ps.setString(2, respuesta.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean actualizarContrasenaPorUsuario(String nombreUsuario, String nuevaContrasena) {
        String sql = "UPDATE usuario SET Contrasena = ? WHERE Nombre_Usuario = ? AND Estado = 1";
        try (Connection cn = Conexion.conectar();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, nuevaContrasena);
            ps.setString(2, nombreUsuario);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    // --- MÉTODOS DE VALIDACIÓN ---

    public boolean existeNombreUsuario(String nombreUsuario, int idExcluir) {
        String sql = "SELECT COUNT(*) FROM usuario WHERE Nombre_Usuario = ? AND Id_Usuario != ?";
        try (Connection cn = Conexion.conectar(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, nombreUsuario);
            ps.setInt(2, idExcluir);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1) > 0;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean existeCorreo(String correo, int idExcluir) {
        String sql = "SELECT COUNT(*) FROM usuario WHERE Correo = ? AND Id_Usuario != ?";
        try (Connection cn = Conexion.conectar(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, correo);
            ps.setInt(2, idExcluir);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1) > 0;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    // --- HELPER DE VALIDACIÓN ENUM ---

    private String normalizarRol(String rol) {
        if (rol == null || rol.trim().isEmpty()) {
            return "USUARIO";
        }
        String rolLimpio = rol.trim().toUpperCase();
        if (rolLimpio.contains("ADMIN")) {
            return "ADMINISTRADOR";
        }
        return "USUARIO";
    }
}