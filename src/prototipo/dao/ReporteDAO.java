package prototipo.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import prototipo.database.Conexion;
import prototipo.model.Reporte;
import prototipo.model.Evento;

public class ReporteDAO {

    public List<Reporte> listarHistorial() {
        List<Reporte> lista = new ArrayList<>();

        String sql = "SELECT r.Id_Reporte, r.Nombre_Reporte, tr.Nombre_Tipo AS tipo_reporte, "
                   + "r.Fecha_Generacion, r.Archivo_PDF, r.Id_Usuario, "
                   + "COALESCE(u.nombre, 'Administrador') AS nombre_usuario "
                   + "FROM reporte r "
                   + "INNER JOIN tipo_reporte tr ON r.Id_Tipo_Reporte = tr.Id_Tipo_Reporte "
                   + "LEFT JOIN usuario u ON r.Id_Usuario = u.id_usuario "
                   + "ORDER BY r.Id_Reporte DESC";

        try (Connection conn = Conexion.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                lista.add(new Reporte(
                        rs.getInt("Id_Reporte"),
                        rs.getString("Nombre_Reporte"),
                        rs.getString("tipo_reporte"),
                        rs.getString("Fecha_Generacion"),
                        rs.getString("Archivo_PDF"),
                        "",
                        rs.getInt("Id_Usuario"),
                        rs.getString("nombre_usuario")
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return lista;
    }

    public List<Evento> obtenerEventosParaReporte(String tipoFiltro, String estadoFiltro, String fechaInicio, String fechaFin) {
        List<Evento> lista = new ArrayList<>();

        StringBuilder sql = new StringBuilder();
        sql.append("SELECT e.id_evento, ")
           .append("       e.nombre_evento AS nombre, ")
           .append("       te.nombre_tipo AS tipo, ")
           .append("       ee.nombre_estado AS estado, ")
           .append("       e.fecha, ")
           .append("       e.hora, ")
           .append("       l.nombre_lugar AS lugar, ")
           .append("       tc.nombre_convocatoria AS programa_participante, ")
           .append("       GROUP_CONCAT(g.Nombre_Grupo ORDER BY g.Nombre_Grupo SEPARATOR ', ') AS grupos_participantes ")
           .append("FROM evento e ")
           .append("LEFT JOIN tipo_evento te ON e.id_tipo_evento = te.id_tipo_evento ")
           .append("LEFT JOIN estado_evento ee ON e.id_estado_evento = ee.id_estado_evento ")
           .append("LEFT JOIN lugar l ON e.id_lugar = l.id_lugar ")
           .append("LEFT JOIN tipo_convocatoria tc ON e.id_tipo_convocatoria = tc.id_tipo_convocatoria ")
           .append("LEFT JOIN evento_grupo eg ON e.id_evento = eg.Id_Evento ")
           .append("LEFT JOIN grupo g ON eg.Id_Grupo = g.Id_Grupo ")
           .append("WHERE 1=1 ");

        boolean filtrarTipo = tipoFiltro != null && !tipoFiltro.equalsIgnoreCase("TODOS") && !tipoFiltro.trim().isEmpty();

        if (filtrarTipo) {
            sql.append("AND te.nombre_tipo LIKE ? ");
        }
        if (fechaInicio != null && !fechaInicio.trim().isEmpty()) {
            sql.append("AND e.fecha >= ? ");
        }
        if (fechaFin != null && !fechaFin.trim().isEmpty()) {
            sql.append("AND e.fecha <= ? ");
        }

        sql.append("GROUP BY e.id_evento ");
        sql.append("ORDER BY e.fecha ASC");

        try (Connection conn = Conexion.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql.toString())) {

            int index = 1;
            if (filtrarTipo) {

                stmt.setString(index++, "%" + tipoFiltro + "%");
            }
            if (fechaInicio != null && !fechaInicio.trim().isEmpty()) {
                stmt.setString(index++, fechaInicio);
            }
            if (fechaFin != null && !fechaFin.trim().isEmpty()) {
                stmt.setString(index++, fechaFin);
            }

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    java.sql.Date sqlFecha = rs.getDate("fecha");
                    LocalDate fechaLocalDate = (sqlFecha != null) ? sqlFecha.toLocalDate() : null;

                    java.sql.Time sqlHora = rs.getTime("hora");
                    String horaStr = (sqlHora != null) ? sqlHora.toString() : "";

                    lista.add(new Evento(
                            rs.getInt("id_evento"),
                            rs.getString("nombre") != null ? rs.getString("nombre") : "",
                            0,
                            rs.getString("tipo") != null ? rs.getString("tipo") : "",
                            fechaLocalDate,
                            parsearHoraSegura(horaStr),
                            0,
                            rs.getString("lugar") != null ? rs.getString("lugar") : "",
                            "",
                            0,
                            rs.getString("estado") != null ? rs.getString("estado") : "",
                            0,
                            rs.getString("programa_participante") != null ? rs.getString("programa_participante") : "",
                            null,
                            null,
                            0,
                            null,
                            rs.getString("grupos_participantes")
                    ));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return lista;
    }

    public boolean insertar(Reporte r, int idTipoReporte) {
        String sql = "INSERT INTO reporte (Nombre_Reporte, Id_Tipo_Reporte, Fecha_Generacion, Archivo_PDF, Id_Usuario) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = Conexion.conectar(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, r.nombreReporte());
            stmt.setInt(2, idTipoReporte);
            stmt.setString(3, r.fechaGeneracion());
            stmt.setString(4, r.archivoPdf());
            stmt.setInt(5, r.idUsuario());

            return stmt.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean eliminar(int idReporte) {
        String sql = "DELETE FROM reporte WHERE Id_Reporte = ?";
        try (Connection conn = Conexion.conectar(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idReporte);
            return stmt.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    private LocalTime parsearHoraSegura(String horaStr) {
        if (horaStr == null || horaStr.trim().isEmpty()) {
            return null;
        }
        try {
            if (horaStr.length() == 5) {
                horaStr += ":00";
            }
            return LocalTime.parse(horaStr);
        } catch (Exception e) {
            return null;
        }
    }
}