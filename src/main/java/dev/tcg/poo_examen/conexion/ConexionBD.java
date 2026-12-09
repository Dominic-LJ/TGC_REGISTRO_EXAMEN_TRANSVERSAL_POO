package dev.tcg.poo_examen.conexion;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
public class ConexionBD {
// FALTA COMPLETAR
    private static final String URL = "jdbc:mysql://;
    private static final String USUARIO = "root";
    private static final String CLAVE = "Dev1313!";

    private ConexionBD() {
    }


    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }
}

