package com.mycompany.proyectofemjwt.config;

import java.io.IOException;
import java.io.InputStream;
import java.net.http.HttpClient;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

/**
 * Gestor de configuración centralizada de la aplicación.
 * Lee los parámetros y credenciales desde 'application.properties'
 * para garantizar que ninguna contraseña o llave quede expuesta en el código fuente.
 */
@Component
public class AppConfig {

    private static final Logger LOGGER = Logger.getLogger(AppConfig.class.getName());
    private static final String CONFIG_FILE = "application.properties";
    private static AppConfig instance;
    private final Properties properties;

    private AppConfig() {
        properties = new Properties();
        cargarPropiedades();
    }

    /**
     * Obtiene la instancia única de AppConfig (Patrón Singleton).
     */
    public static synchronized AppConfig getInstance() {
        if (instance == null) {
            instance = new AppConfig();
        }
        return instance;
    }

    private void cargarPropiedades() {
        try (InputStream input = getClass().getClassLoader().getResourceAsStream(CONFIG_FILE)) {
            if (input == null) {
                LOGGER.log(Level.WARNING, "No se encontró el archivo {0} en el classpath. Se usarán valores por defecto.", CONFIG_FILE);
                return;
            }
            properties.load(input);
            LOGGER.info("Configuración cargada exitosamente desde " + CONFIG_FILE);
        } catch (IOException ex) {
            LOGGER.log(Level.SEVERE, "Error al leer el archivo de configuración: " + CONFIG_FILE, ex);
        }
    }

    // ==========================================
    // Métodos de acceso a Base de Datos
    // ==========================================
    public String getDbDriver() {
        return properties.getProperty("db.driver", "com.mysql.cj.jdbc.Driver");
    }

    public String getDbUrl() {
        return properties.getProperty("db.url", "jdbc:mysql://localhost:3306/fem?useSSL=false&serverTimezone=America/Bogota&allowPublicKeyRetrieval=true");
    }

    public String getDbUser() {
        return properties.getProperty("db.user", "root");
    }

    public String getDbPassword() {
        return properties.getProperty("db.password", "");
    }

    // ==========================================
    // Parámetros de Reglas de Negocio
    // ==========================================
    public int getOtpVigenciaMinutos() {
        try {
            return Integer.parseInt(properties.getProperty("otp.vigencia.minutos", "10"));
        } catch (NumberFormatException e) {
            return 10;
        }
    }

    public double getEndeudamientoMaxPorcentaje() {
        try {
            return Double.parseDouble(properties.getProperty("prestamo.endeudamiento.max.porcentaje", "0.50"));
        } catch (NumberFormatException e) {
            return 0.50;
        }
    }

    public int getOtpMaxIntentos() {
        try {
            return Integer.parseInt(properties.getProperty("otp.max.intentos", "3"));
        } catch (NumberFormatException e) {
            return 3;
        }
    }

    // ==========================================
    // Configuración de WhatsApp
    // ==========================================
    public String getWhatsappProvider() {
        return properties.getProperty("whatsapp.provider", "SIMULATED");
    }

    public String getCallmebotPhone() {
        return properties.getProperty("whatsapp.callmebot.phone", "");
    }

    public String getCallmebotApikey() {
        return properties.getProperty("whatsapp.callmebot.apikey", "");
    }

    public String getTwilioAccountSid() {
        return properties.getProperty("whatsapp.twilio.account-sid", "");
    }

    public String getTwilioAuthToken() {
        return properties.getProperty("whatsapp.twilio.auth-token", "");
    }

    public String getTwilioFrom() {
        return properties.getProperty("whatsapp.twilio.from", "whatsapp:+14155238886");
    }

    public String getProperty(String key, String defaultValue) {
        return properties.getProperty(key, defaultValue);
    }
    
    @Bean
    public HttpClient httpClient() {
        return HttpClient.newHttpClient();
    }
}
