package duocuc.cl.ruta_limpia.conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {


    private static final String URL = "jdbc:mysql://localhost:3306/ruta_limpia";
    private static final String USUARIO = "root";
    private static final String CLAVE = "duoc2026"; // recuerda que el proyecto es publico por eso no esta la clave

    private ConexionBD() {
    }

    // Abre una conexión nueva. Quien la pide es responsable de cerrarla.
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }


    // La rúbrica pide tener un método para obtener y otro para cerrar.
    public static void cerrar(Connection conexion) {
        if (conexion != null) {
            try {
                conexion.close();
            } catch (SQLException e) {
                System.err.println("No se pudo cerrar la conexión: " + e.getMessage());
            }
        }
    }
}