package com.mycompany.proyectofemjwt.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.springframework.stereotype.Component;

/**
 * Gestor de conexiones a la base de datos MySQL (JDBC).
 * Obtiene las credenciales y URL desde AppConfig para cumplir con las exigencias
 * de seguridad (no codificar contraseñas de forma fija).
 */
@Component
public class DatabaseConnection {

    private static final Logger LOGGER = Logger.getLogger(DatabaseConnection.class.getName());
    private static final AppConfig CONFIG = AppConfig.getInstance();

    static {
        try {
            Class.forName(CONFIG.getDbDriver());
            LOGGER.info("Driver JDBC cargado satisfactoriamente: " + CONFIG.getDbDriver());
        } catch (ClassNotFoundException ex) {
            LOGGER.log(Level.SEVERE, "No se encontró el driver JDBC de MySQL en el classpath.", ex);
        }
    }

    /**
     * Constructor privado para prevenir instanciación directa (clase utilitaria).
     */
    private DatabaseConnection() {
    }

    /**
     * Obtiene una nueva conexión a la base de datos relacional.
     *
     * @return Connection abierta lista para transacciones o consultas.
     * @throws SQLException Si ocurre un error de conexión o autenticación.
     */
    public static Connection getConnection() throws SQLException {
        try {
            return DriverManager.getConnection(
                    CONFIG.getDbUrl(),
                    CONFIG.getDbUser(),
                    CONFIG.getDbPassword()
            );
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Fallo al conectar con la base de datos FEM. "
                    + "Verifique que MySQL esté iniciado (ej. XAMPP/Workbench) y la base de datos 'fem' exista.", ex);
            throw ex;
        }
    }

    /**
     * Cierra de forma segura cualquier recurso JDBC (Connection, Statement, ResultSet).
     *
     * @param resource Recurso a cerrar.
     */
    public static void close(AutoCloseable resource) {
        if (resource != null) {
            try {
                resource.close();
            } catch (Exception ex) {
                LOGGER.log(Level.WARNING, "Error al cerrar recurso de base de datos", ex);
            }
        }
    }

    /**
     * Método utilitario para verificar si la base de datos responde correctamente.
     * Muy útil para la verificación en la sustentación del proyecto.
     *
     * @return true si la conexión fue exitosa, false en caso contrario.
     */
    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            boolean isValid = conn != null && !conn.isClosed();
            if (isValid) {
                System.out.println(">>> [CONEXIÓN EXITOSA] Conexión establecida con la base de datos FEM.");
            }
            return isValid;
        } catch (SQLException ex) {
            System.err.println(">>> [ERROR DE CONEXIÓN] " + ex.getMessage());
            return false;
        }
    }
}
