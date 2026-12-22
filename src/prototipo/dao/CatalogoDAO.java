package prototipo.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import prototipo.model.ComboItem;
import java.util.ArrayList;
import java.util.List;
import java.sql.Statement;
import prototipo.database.Conexion;

public class CatalogoDAO {

    public int obtenerOCrearLugar(String nombreLugar) {
        if (nombreLugar == null || nombreLugar.trim().isEmpty()) {
            return -1;
        }

        String nombreLimpio = nombreLugar.trim();

        String sqlBuscar = "SELECT Id_Lugar FROM LUGAR WHERE LOWER(Nombre_Lugar) = LOWER(?)";
        try (Connection cn = Conexion.conectar();
             PreparedStatement ps = cn.prepareStatement(sqlBuscar)) {

            ps.setString(1, nombreLimpio);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("Id_Lugar");
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al buscar lugar: " + e.getMessage());
        }

        String sqlInsertar = "INSERT INTO LUGAR (Nombre_Lugar) VALUES (?)";
        try (Connection cn = Conexion.conectar();
             PreparedStatement ps = cn.prepareStatement(sqlInsertar, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, nombreLimpio);
            ps.executeUpdate();

            try (ResultSet rsKey = ps.getGeneratedKeys()) {
                if (rsKey.next()) {
                    return rsKey.getInt(1);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al insertar nuevo lugar: " + e.getMessage());
        }

        return -1;
    }

    public List<ComboItem> obtenerTiposEvento() {
        List<ComboItem> lista = new ArrayList<>();
        String sql = "SELECT Id_Tipo_Evento, Nombre_Tipo FROM TIPO_EVENTO ORDER BY Id_Tipo_Evento ASC";

        try (Connection cn = Conexion.conectar();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(new ComboItem(rs.getInt("Id_Tipo_Evento"), rs.getString("Nombre_Tipo")));
            }
        } catch (SQLException e) {
            System.err.println("Error al cargar catálogo de Tipos de Evento: " + e.getMessage());
        }
        return lista;
    }

    public List<ComboItem> obtenerEstadosEvento() {
        List<ComboItem> lista = new ArrayList<>();
        String sql = "SELECT Id_Estado_Evento, Nombre_Estado FROM ESTADO_EVENTO ORDER BY Id_Estado_Evento ASC";

        try (Connection cn = Conexion.conectar();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(new ComboItem(rs.getInt("Id_Estado_Evento"), rs.getString("Nombre_Estado")));
            }
        } catch (SQLException e) {
            System.err.println("Error al cargar catálogo de Estados: " + e.getMessage());
        }
        return lista;
    }

    public List<ComboItem> obtenerTiposConvocatoria() {
        List<ComboItem> lista = new ArrayList<>();
        String sql = "SELECT Id_Tipo_Convocatoria, Nombre_Convocatoria FROM TIPO_CONVOCATORIA ORDER BY Id_Tipo_Convocatoria ASC";

        try (Connection cn = Conexion.conectar();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(new ComboItem(rs.getInt("Id_Tipo_Convocatoria"), rs.getString("Nombre_Convocatoria")));
            }
        } catch (SQLException e) {
            System.err.println("Error al cargar catálogo de Convocatorias: " + e.getMessage());
        }
        return lista;
    }

    public List<String> obtenerNombresLugares() {
    List<String> lugares = new ArrayList<>();
    String sql = "SELECT DISTINCT Nombre_Lugar FROM LUGAR WHERE Nombre_Lugar IS NOT NULL AND TRIM(Nombre_Lugar) != '' ORDER BY Nombre_Lugar ASC";

    try (Connection cn = Conexion.conectar();
         PreparedStatement ps = cn.prepareStatement(sql);
         ResultSet rs = ps.executeQuery()) {

        while (rs.next()) {
            lugares.add(rs.getString("Nombre_Lugar"));
        }

    } catch (SQLException e) {
        System.err.println("Error al cargar lista de nombres de lugares: " + e.getMessage());
    }

    return lugares;
}
}