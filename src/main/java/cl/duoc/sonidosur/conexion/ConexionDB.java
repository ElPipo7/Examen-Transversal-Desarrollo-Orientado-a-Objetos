package cl.duoc.sonidosur.conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionDB {

    private static final String URL = "jdbc:mysql://localhost:3306/sonidosur";
    private static final String USER = "root";
    private static final String PASSWORD = ""; // Se debe cambiar dependiendo del equipo

    public static Connection obtenerConexion() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}

