package prototipo.database;

import java.sql.Connection;

public class PruebaConexion {

    public static void main(String[] args) {

        try {

            Connection cn = Conexion.conectar();

            System.out.println("Conexión exitosa.");

            cn.close();

        } catch (Exception e) {

            System.out.println("Error de conexión.");
            e.printStackTrace();

        }

    }

}
