package com.mycompany.proyectofemjwt;

import com.mycompany.proyectofemjwt.config.DatabaseConnection;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class ProyectoFEMJWT {

    public static void main(String[] args) {
        System.out.println("==================================================");
        System.out.println("  INICIANDO SISTEMA WEB FONDO DE EMPLEADOS FEM    ");
        System.out.println("==================================================");

        // Verificar conexión a MySQL antes de levantar el servidor web
        if (DatabaseConnection.testConnection()) {
            System.out.println("Estado BD: Conexión establecida correctamente.");
        } else {
            System.out.println("Estado BD: ADVERTENCIA - No se pudo conectar a MySQL.");
        }

        SpringApplication.run(ProyectoFEMJWT.class, args);
        System.out.println("Servidor Web activo en: http://localhost:8080");
    }
}