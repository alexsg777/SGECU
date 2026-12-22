package prototipo.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import prototipo.database.Conexion;
import prototipo.model.Grupo;

public class GrupoDAO {

    public List<Grupo> listar() {
        List<Grupo> lista = new ArrayList<>();
        String sql = """
            SELECT Id_Grupo, Nombre_Grupo, Generacion, Id_Programa
            FROM grupo
            ORDER BY Nombre_Grupo
            """;
        try (Connection cn = Conexion.conectar();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(mapResultSetAGrupo(rs));
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return lista;
    }

    public List<Grupo> listarPorPrograma(int idPrograma) {
        List<Grupo> lista = new ArrayList<>();
        String sql = """
            SELECT Id_Grupo, Nombre_Grupo, Generacion, Id_Programa
            FROM grupo
            WHERE Id_Programa = ?
            ORDER BY Nombre_Grupo
            """;
        try (Connection cn = Conexion.conectar();
             PreparedStatement pst = cn.prepareStatement(sql)) {

            pst.setInt(1, idPrograma);
            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapResultSetAGrupo(rs));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return lista;
    }

    public int insertar(Grupo grupo) {
        String sql = """
            INSERT INTO grupo(Nombre_Grupo, Generacion, Id_Programa)
            VALUES(?, ?, ?)
            """;
        try (Connection cn = Conexion.conectar();
             PreparedStatement pst = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pst.setString(1, grupo.nombre());
            pst.setInt(2, grupo.generacion());
            pst.setInt(3, grupo.idPrograma());

            int filasAfectadas = pst.executeUpdate();
            if (filasAfectadas > 0) {
                try (ResultSet rs = pst.getGeneratedKeys()) {
                    if (rs.next()) {
                        return rs.getInt(1);
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return -1;
    }

    public boolean actualizar(Grupo grupo) {
        String sql = """
            UPDATE grupo
            SET Nombre_Grupo = ?, Generacion = ?, Id_Programa = ?
            WHERE Id_Grupo = ?
            """;
        try (Connection cn = Conexion.conectar();
             PreparedStatement pst = cn.prepareStatement(sql)) {

            pst.setString(1, grupo.nombre());
            pst.setInt(2, grupo.generacion());
            pst.setInt(3, grupo.idPrograma());
            pst.setInt(4, grupo.idGrupo());

            return pst.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean eliminar(int idGrupo) {
        String sql = "DELETE FROM grupo WHERE Id_Grupo = ?";
        try (Connection cn = Conexion.conectar();
             PreparedStatement pst = cn.prepareStatement(sql)) {

            pst.setInt(1, idGrupo);
            return pst.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    private Grupo mapResultSetAGrupo(ResultSet rs) throws Exception {
        return new Grupo(
            rs.getInt("Id_Grupo"),
            rs.getString("Nombre_Grupo"),
            rs.getInt("Generacion"),
            rs.getInt("Id_Programa")
        );
    }
}