package prototipo.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import prototipo.database.Conexion;
import prototipo.model.ProgramaEducativo;

public class ProgramaEducativoDAO {

    public List<ProgramaEducativo> listar() {
        List<ProgramaEducativo> lista = new ArrayList<>();
        String sql = """
                SELECT Id_Programa, Nombre_Programa, Siglas
                FROM programa_educativo
                ORDER BY Nombre_Programa
                """;

        try (Connection cn = Conexion.conectar();
             PreparedStatement pst = cn.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {
                lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error al listar programas educativos: " + e.getMessage());
        }
        return lista;
    }

    public boolean insertar(ProgramaEducativo programa) {
        String sql = """
            INSERT INTO programa_educativo (Nombre_Programa, Siglas)
            VALUES (?, ?)
            """;

        try (Connection cn = Conexion.conectar();
             PreparedStatement pst = cn.prepareStatement(sql)) {

            pst.setString(1, programa.nombre());
            pst.setString(2, programa.siglas());
            return pst.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al insertar programa educativo: " + e.getMessage());
            return false;
        }
    }

    public boolean actualizar(ProgramaEducativo programa) {
        String sql = """
            UPDATE programa_educativo
            SET Nombre_Programa = ?, Siglas = ?
            WHERE Id_Programa = ?
            """;

        try (Connection cn = Conexion.conectar();
             PreparedStatement pst = cn.prepareStatement(sql)) {

            pst.setString(1, programa.nombre());
            pst.setString(2, programa.siglas());
            pst.setInt(3, programa.idPrograma());
            return pst.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al actualizar programa educativo: " + e.getMessage());
            return false;
        }
    }

    public boolean eliminar(int idPrograma) {
        String sql = "DELETE FROM programa_educativo WHERE Id_Programa = ?";

        try (Connection cn = Conexion.conectar();
             PreparedStatement pst = cn.prepareStatement(sql)) {

            pst.setInt(1, idPrograma);
            return pst.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al eliminar programa educativo: " + e.getMessage());
            return false;
        }
    }

    private ProgramaEducativo mapear(ResultSet rs) throws SQLException {
        return new ProgramaEducativo(
                rs.getInt("Id_Programa"),
                rs.getString("Nombre_Programa"),
                rs.getString("Siglas")
        );
    }
}
