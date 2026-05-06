package utilidades;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Clase para conectar la base de datos MySQL EcoVida
 */
public class ConexionDB {
    
    //Configuración de datos
    private static final String DRIVER = "com.mysql.cj.jdbc.Driver";
    private static final String URL = "jdbc:mysql://localhost:3306/ecovida?useSSL=false&serverTimezone=UTC";
    private static final String USUARIO = "root"; 
    private static final String PASSWORD = "0321";

    //Carga de driver
    static {
        try {
            Class.forName(DRIVER);
        } catch (ClassNotFoundException e) {
            System.err.println("¡Error crítico! No se encontró el driver de MySQL: " + e.getMessage());
            System.err.println("Asegúrate de tener mysql-connector-j en tu pom.xml");
        }
    }

    // Obtener conexión
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, PASSWORD);
    }
 
    //Cerrar conexion
    public static void cerrar(Connection cn) {
        if (cn != null) {
            try { cn.close(); } catch (SQLException e) {
                System.err.println("Error al cerrar Connection: " + e.getMessage());
            }
        }
    }
 
    public static void cerrar(java.sql.PreparedStatement ps) {
        if (ps != null) {
            try { ps.close(); } catch (SQLException e) {
                System.err.println("Error al cerrar PreparedStatement: " + e.getMessage());
            }
        }
    }
 
    public static void cerrar(java.sql.ResultSet rs) {
        if (rs != null) {
            try { rs.close(); } catch (SQLException e) {
                System.err.println("Error al cerrar ResultSet: " + e.getMessage());
            }
        }
    }

    public static void cerrar(java.sql.ResultSet rs,
                               java.sql.PreparedStatement ps,
                               Connection cn) {
        cerrar(rs);
        cerrar(ps);
        cerrar(cn);
    }
}