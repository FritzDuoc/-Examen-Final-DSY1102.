package cl.duoc.puntografico.conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Centraliza los parámetros y métodos de conexión a la base de datos local MySQL.
 */
public final class Conexion {
    private static final String URL =
            "jdbc:mysql://localhost:3306/puntografico_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Santiago";
    private static final String USUARIO = "root";
    private static final String CLAVE = "";

    private Conexion() {
    }

    /** Abre una nueva conexión JDBC usando la configuración centralizada. */
    public static Connection conectar() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }

    /** Cierra la conexión recibida si sigue abierta. */
    public static void cerrar(Connection conexion) {
        if (conexion != null) {
            try {
                if (!conexion.isClosed()) {
                    conexion.close();
                }
            } catch (SQLException e) {
                throw new IllegalStateException("No se pudo cerrar la conexión a la base de datos.", e);
            }
        }
    }
}
