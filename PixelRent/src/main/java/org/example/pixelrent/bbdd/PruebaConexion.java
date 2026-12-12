package org.example.pixelrent.bbdd;

import java.sql.Connection;
import java.sql.SQLException;

public class PruebaConexion {
    public static void main(String[] args) {
        try (Connection conexion = ConexionBD.obtenerConexion()) {
            System.out.println("Conexión a PixelRent realizada correctamente.");
        } catch (SQLException e) {
            System.out.println("No fue posible conectar con MySQL: " + e.getMessage());
        }
    }
}
