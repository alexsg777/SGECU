package prototipo.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Types;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import prototipo.database.Conexion;
import prototipo.model.Notificacion;

public class NotificacionDAO {

    public List<Notificacion> listar() {
        List<Notificacion> lista = new ArrayList<>();
        String sql = """
            SELECT n.Id_Notificacion, n.Mensaje, n.Fecha_Generacion, n.Leida, n.Id_Evento,
                   COALESCE(e.Nombre_Evento, 'Evento no disponible') AS Nombre_Evento
            FROM notificacion n
            LEFT JOIN evento e ON n.Id_Evento = e.Id_Evento
            ORDER BY n.Fecha_Generacion DESC
            """;

        try (Connection cn = Conexion.conectar(); PreparedStatement ps = cn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(new Notificacion(
                        rs.getInt("Id_Notificacion"),
                        rs.getString("Mensaje"),
                        rs.getString("Fecha_Generacion"),
                        rs.getBoolean("Leida"),
                        rs.getInt("Id_Evento"),
                        rs.getString("Nombre_Evento")
                ));
            }
        } catch (Exception ex) {
            System.err.println(" Error al consultar notificaciones: " + ex.getMessage());
            ex.printStackTrace();
        }
        return lista;
    }

    public boolean marcarTodasComoLeidas() {
        String sql = "UPDATE notificacion SET Leida = 1 WHERE Leida = 0";
        try (Connection cn = Conexion.conectar(); PreparedStatement pst = cn.prepareStatement(sql)) {
            pst.executeUpdate();
            return true;
        } catch (Exception e) {
            System.err.println(" Error al marcar notificaciones como leídas: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public boolean marcarComoLeida(int idNotificacion) {
        String sql = "UPDATE notificacion SET Leida = 1 WHERE Id_Notificacion = ?";
        try (Connection cn = Conexion.conectar(); PreparedStatement pst = cn.prepareStatement(sql)) {
            pst.setInt(1, idNotificacion);
            return pst.executeUpdate() > 0;
        } catch (Exception e) {
            System.err.println(" Error al marcar la notificación " + idNotificacion + " como leída: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public boolean limpiarHistorial() {
        String sql = "DELETE FROM notificacion";
        try (Connection cn = Conexion.conectar(); PreparedStatement pst = cn.prepareStatement(sql)) {
            pst.executeUpdate();
            return true;
        } catch (Exception e) {
            System.err.println(" Error al limpiar historial de notificaciones: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public boolean insertarAlertaAutomatica(String mensaje, int idEvento) {
        String sql = """
            INSERT INTO notificacion (Mensaje, Fecha_Generacion, Leida, Id_Evento)
            VALUES (?, NOW(), 0, ?)
            """;

        try (Connection cn = Conexion.conectar(); PreparedStatement pst = cn.prepareStatement(sql)) {

            pst.setString(1, mensaje);

            if (idEvento > 0) {
                pst.setInt(2, idEvento);
            } else {
                pst.setNull(2, Types.INTEGER);
            }

            return pst.executeUpdate() > 0;
        } catch (Exception e) {
            System.err.println(" ERROR AL GENERAR ALERTA AUTOMÁTICA EN BD: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public boolean existeAlertaParaEventoYMensaje(int idEvento, String coincidenciaMensaje) {
        String sql = "SELECT COUNT(*) FROM notificacion WHERE Id_Evento = ? AND Mensaje LIKE ?";
        try (Connection cn = Conexion.conectar(); PreparedStatement pst = cn.prepareStatement(sql)) {

            pst.setInt(1, idEvento);
            pst.setString(2, "%" + coincidenciaMensaje + "%");

            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (Exception e) {
            System.err.println("Error al comprobar duplicado de notificación: " + e.getMessage());
        }
        return false;
    }

    public boolean eliminarRecordatoriosPorEvento(int idEvento) {
        String sql = "DELETE FROM notificacion WHERE Id_Evento = ? AND Mensaje LIKE '%Recordatorio%'";
        try (Connection cn = Conexion.conectar(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, idEvento);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al eliminar recordatorios obsoletos: " + e.getMessage());
            return false;
        }
    }
}
