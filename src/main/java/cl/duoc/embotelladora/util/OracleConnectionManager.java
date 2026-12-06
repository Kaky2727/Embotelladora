package cl.duoc.embotelladora.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

// Clase encargada de centralizar la conexión hacia Oracle Cloud.
// Cumple con el indicador de tener una clase dedicada a gestionar y cerrar la conexión.
public final class OracleConnectionManager {

    // ruta de la ubicación exacta de tu Wallet en mi PC.
    private static final String WALLET_PATH = "C:/Users/usuario/Desktop/Embotelladora/Sql/Wallet_Secuela";

    // alias o nombre de conexion que aparece dentro del archivo tnsnames.ora de tu Wallet
    private static final String TNS_ALIAS = "secuela_high";

    // url de Oracle de  ADMIN para indicar donde esta mi Wallet
    private static final String DB_URL = "jdbc:oracle:thin:@" + TNS_ALIAS + "?TNS_ADMIN=" + WALLET_PATH;

    // credenciales del usuario de OC/Datos privados para que otras partes del programa no puedan ver la clave ni el usuario
    private static final String DB_USER = "EMBOTELLADORA";
    private static final String DB_PASS = "Duocuc12345.";

    // evita crear copias innecesarias de esta clase; se usa directo para pedir la conexión.
    private OracleConnectionManager() {}

    // abre y retorna una nueva conexión activa hacia Oracle Cloud.
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
    }

    // Cierra de forma segura una conexión si sigue abierta.
    public static void closeConnection(Connection conn) {
        if (conn != null) {
            try {
                if (!conn.isClosed()) {
                    conn.close();
                    System.out.println("Conexion cerrada correctamente, Nos Vemos.");
                }
            } catch (SQLException e) {
                System.err.println("Error al cerrar conexion Oracle: " + e.getMessage());
            }
        }
    }
}
