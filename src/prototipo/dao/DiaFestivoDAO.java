package prototipo.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import prototipo.database.Conexion;

public class DiaFestivoDAO {

    public Map<LocalDate, String> listarComoMapa(int anio) {
        Map<LocalDate, String> mapa = new HashMap<>();

        String sql = """
            SELECT
                CASE
                    WHEN es_recurrente = 1 THEN STR_TO_DATE(CONCAT(?, '-', LPAD(mes, 2, '0'), '-', LPAD(dia, 2, '0')), '%Y-%m-%d')
                    ELSE fecha
                END AS fecha_calculada,
                descripcion
            FROM dia_festivo
            WHERE
                (es_recurrente = 1)
                OR (es_recurrente = 0 AND YEAR(fecha) = ?)
            ORDER BY fecha_calculada ASC
        """;

        try (Connection cn = Conexion.conectar();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, anio);
            ps.setInt(2, anio);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    java.sql.Date sqlDate = rs.getDate("fecha_calculada");
                    if (sqlDate != null) {
                        LocalDate fecha = sqlDate.toLocalDate();
                        String descripcion = rs.getString("descripcion");
                        mapa.put(fecha, descripcion);
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al consultar dia_festivo para el año " + anio + ": " + e.getMessage());
        }

        return mapa;
    }

    public Map<LocalDate, String> listarComoMapa() {
        return listarComoMapa(LocalDate.now().getYear());
    }
}