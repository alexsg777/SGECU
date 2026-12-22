package prototipo.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Time;
import java.sql.Types;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import prototipo.database.Conexion;
import prototipo.model.Evento;

public class EventoDAO {

    private static final String SQL_SELECT_BASE
            = "SELECT e.Id_Evento, e.Nombre_Evento, e.Id_Tipo_Evento, v.Tipo_Evento, "
            + "e.Fecha, e.Hora, e.Id_Lugar, v.Lugar, e.Descripcion, "
            + "e.Id_Estado_Evento, v.Estado_Evento, "
            + "e.Id_Tipo_Convocatoria, v.Tipo_Convocatoria, "
            + "e.Id_Motivo_Cancelacion, v.Motivo_Cancelacion, e.Id_Usuario, v.Nombre_Usuario "
            + "FROM EVENTO e "
            + "JOIN VISTA_EVENTOS_COMPLETOS v ON v.Id_Evento = e.Id_Evento ";

    public List<Evento> listar() {
        List<Evento> lista = new ArrayList<>();
        String sql = SQL_SELECT_BASE + "ORDER BY e.Fecha DESC, e.Hora DESC";

        try (Connection cn = Conexion.conectar(); PreparedStatement ps = cn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(mapearEventoDesdeResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error al listar eventos: " + e.getMessage());
        }
        return lista;
    }

    public int insertar(Evento e) {
        String sql = "INSERT INTO EVENTO (Nombre_Evento, Id_Tipo_Evento, Fecha, Hora, Id_Lugar, "
                + "Descripcion, Id_Estado_Evento, Id_Tipo_Convocatoria, Id_Motivo_Cancelacion, Id_Usuario) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection cn = Conexion.conectar(); PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, e.nombreEvento());
            ps.setInt(2, e.idTipoEvento());
            ps.setDate(3, e.fecha() != null ? Date.valueOf(e.fecha()) : null);
            ps.setTime(4, e.hora() != null ? Time.valueOf(e.hora()) : null);
            ps.setInt(5, e.idLugar());
            ps.setString(6, e.descripcion());
            ps.setInt(7, e.idEstadoEvento());
            ps.setInt(8, e.idTipoConvocatoria());

            if (e.idMotivoCancelacion() != null && e.idMotivoCancelacion() > 0) {
                ps.setInt(9, e.idMotivoCancelacion());
            } else {
                ps.setNull(9, Types.INTEGER);
            }

            ps.setInt(10, e.idUsuario());

            int filasAfectadas = ps.executeUpdate();
            if (filasAfectadas > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        return rs.getInt(1);
                    }
                }
            }
        } catch (SQLException ex) {
            System.err.println("Error al insertar evento: " + ex.getMessage());
        }
        return -1;
    }

    public boolean actualizar(Evento e) {
        String sql = "UPDATE EVENTO SET Nombre_Evento=?, Id_Tipo_Evento=?, Fecha=?, Hora=?, "
                + "Id_Lugar=?, Descripcion=?, Id_Estado_Evento=?, Id_Tipo_Convocatoria=?, "
                + "Id_Motivo_Cancelacion=? WHERE Id_Evento=?";

        try (Connection cn = Conexion.conectar(); PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, e.nombreEvento());
            ps.setInt(2, e.idTipoEvento());
            ps.setDate(3, e.fecha() != null ? Date.valueOf(e.fecha()) : null);
            ps.setTime(4, e.hora() != null ? Time.valueOf(e.hora()) : null);
            ps.setInt(5, e.idLugar());
            ps.setString(6, e.descripcion());
            ps.setInt(7, e.idEstadoEvento());
            ps.setInt(8, e.idTipoConvocatoria());

            if (e.idMotivoCancelacion() != null && e.idMotivoCancelacion() > 0) {
                ps.setInt(9, e.idMotivoCancelacion());
            } else {
                ps.setNull(9, Types.INTEGER);
            }

            ps.setInt(10, e.idEvento());

            boolean exito = ps.executeUpdate() > 0;

            // Si el evento se actualizó correctamente, limpiamos sus recordatorios obsoletos
            if (exito) {
                new NotificacionDAO().eliminarRecordatoriosPorEvento(e.idEvento());
            }

            return exito;
        } catch (SQLException ex) {
            System.err.println("Error al actualizar evento: " + ex.getMessage());
            return false;
        }
    }

    public Integer obtenerOCrearMotivoCancelacion(String tipoMotivo, String descripcion) {
        if (descripcion == null || descripcion.trim().isEmpty()) {
            return null;
        }

        String sqlSelect = "SELECT Id_Motivo FROM MOTIVO_CANCELACION WHERE UPPER(Descripcion) = UPPER(?)";
        String sqlInsert = "INSERT INTO MOTIVO_CANCELACION (Tipo_Motivo, Descripcion) VALUES (?, ?)";

        try (Connection cn = Conexion.conectar()) {

            try (PreparedStatement ps = cn.prepareStatement(sqlSelect)) {
                ps.setString(1, descripcion.trim());
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return rs.getInt("Id_Motivo");
                    }
                }
            }

            try (PreparedStatement ps = cn.prepareStatement(sqlInsert, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, (tipoMotivo != null && !tipoMotivo.isBlank()) ? tipoMotivo : "Otro");
                ps.setString(2, descripcion.trim());
                int filas = ps.executeUpdate();
                if (filas > 0) {
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (rs.next()) {
                            return rs.getInt(1);
                        }
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al gestionar motivo de cancelación: " + e.getMessage());
        }
        return null;
    }

    public boolean eliminarGruposDeEvento(int idEvento) {
        String sql = "DELETE FROM EVENTO_GRUPO WHERE Id_Evento = ?";
        try (Connection cn = Conexion.conectar(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, idEvento);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("Error al limpiar grupos de evento: " + e.getMessage());
            return false;
        }
    }

    public boolean eliminar(int idEvento) {
        String sqlBorrarGrupos = "DELETE FROM EVENTO_GRUPO WHERE Id_Evento = ?";
        String sqlBorrarEvento = "DELETE FROM EVENTO WHERE Id_Evento = ?";

        try (Connection cn = Conexion.conectar()) {
            cn.setAutoCommit(false);

            try (PreparedStatement ps1 = cn.prepareStatement(sqlBorrarGrupos); PreparedStatement ps2 = cn.prepareStatement(sqlBorrarEvento)) {

                ps1.setInt(1, idEvento);
                ps1.executeUpdate();

                ps2.setInt(1, idEvento);
                int filasAfectadas = ps2.executeUpdate();

                cn.commit();
                return filasAfectadas > 0;

            } catch (SQLException ex) {
                cn.rollback();
                System.err.println("Error en transacción al eliminar evento: " + ex.getMessage());
                return false;
            }
        } catch (SQLException e) {
            System.err.println("Error de conexión al eliminar evento: " + e.getMessage());
            return false;
        }
    }

    public String obtenerDescripcionFestivo(String fecha) {
        LocalDate fechaEvento = LocalDate.parse(fecha);
        String sql = """
            SELECT descripcion
            FROM dia_festivo
            WHERE (es_recurrente = 1 AND mes = ? AND dia = ?)
               OR (es_recurrente = 0 AND fecha = ?)
            LIMIT 1
            """;
        try (Connection cn = Conexion.conectar(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, fechaEvento.getMonthValue());
            ps.setInt(2, fechaEvento.getDayOfMonth());
            ps.setDate(3, Date.valueOf(fechaEvento));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("descripcion");
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al consultar día festivo: " + e.getMessage());
        }
        return null;
    }

    public boolean registrarGrupoEnEvento(int idEvento, int idGrupo) {
        String sql = "INSERT INTO EVENTO_GRUPO (Id_Evento, Id_Grupo) VALUES (?, ?)";
        try (Connection cn = Conexion.conectar(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, idEvento);
            ps.setInt(2, idGrupo);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al registrar grupo en evento: " + e.getMessage());
            return false;
        }
    }

    public List<String> obtenerGruposPorEvento(int idEvento) {
        List<String> grupos = new ArrayList<>();
        String sql = "SELECT g.Nombre_Grupo FROM EVENTO_GRUPO eg "
                + "INNER JOIN GRUPO g ON eg.Id_Grupo = g.Id_Grupo "
                + "WHERE eg.Id_Evento = ?";

        try (Connection cn = Conexion.conectar(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, idEvento);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    grupos.add(rs.getString("Nombre_Grupo"));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al consultar grupos por evento: " + e.getMessage());
        }
        return grupos;
    }

    public int obtenerIdEstadoPorNombre(String nombreEstado) {
        String sql = "SELECT Id_Estado_Evento FROM ESTADO_EVENTO WHERE UPPER(Nombre_Estado) = UPPER(?)";
        try (Connection cn = Conexion.conectar(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, nombreEstado);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("Id_Estado_Evento");
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al consultar ID de estado: " + e.getMessage());
        }
        return -1;
    }

    public int obtenerIdConvocatoriaPorNombre(String nombreConvocatoria) {
        String sql = "SELECT Id_Tipo_Convocatoria FROM TIPO_CONVOCATORIA WHERE UPPER(Nombre_Convocatoria) LIKE UPPER(?)";
        try (Connection cn = Conexion.conectar(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, "%" + nombreConvocatoria + "%");
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("Id_Tipo_Convocatoria");
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al consultar ID de convocatoria: " + e.getMessage());
        }
        return -1;
    }

    private Evento mapearEventoDesdeResultSet(ResultSet rs) throws SQLException {
        Date fechaSql = rs.getDate("Fecha");
        Time horaSql = rs.getTime("Hora");

        LocalDate fecha = (fechaSql != null) ? fechaSql.toLocalDate() : null;
        LocalTime hora = (horaSql != null) ? horaSql.toLocalTime() : null;

        int idMotivoRaw = rs.getInt("Id_Motivo_Cancelacion");
        Integer idMotivoCancelacion = rs.wasNull() ? null : idMotivoRaw;

        return new Evento(
                rs.getInt("Id_Evento"),
                rs.getString("Nombre_Evento"),
                rs.getInt("Id_Tipo_Evento"),
                rs.getString("Tipo_Evento"),
                fecha,
                hora,
                rs.getInt("Id_Lugar"),
                rs.getString("Lugar"),
                rs.getString("Descripcion"),
                rs.getInt("Id_Estado_Evento"),
                rs.getString("Estado_Evento"),
                rs.getInt("Id_Tipo_Convocatoria"),
                rs.getString("Tipo_Convocatoria"),
                idMotivoCancelacion,
                rs.getString("Motivo_Cancelacion"),
                rs.getInt("Id_Usuario"),
                rs.getString("Nombre_Usuario"),
                null
        );
    }

    public List<Evento> listarEventosAEnDias(int diasFaltantes) {
        List<Evento> lista = new ArrayList<>();

        // Uso correcto de DATE_ADD en MariaDB / MySQL
        String sql = SQL_SELECT_BASE
                + "WHERE e.Fecha = DATE_ADD(CURDATE(), INTERVAL ? DAY) "
                + "AND (v.Estado_Evento IS NULL OR UPPER(v.Estado_Evento) != 'CANCELADO') "
                + "ORDER BY e.Hora ASC";

        try (Connection cn = Conexion.conectar(); PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, diasFaltantes);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearEventoDesdeResultSet(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al consultar eventos próximos a " + diasFaltantes + " días: " + e.getMessage());
        }
        return lista;
    }
}
