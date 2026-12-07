package com.mycompany.proyectofemjwt;

import com.mycompany.proyectofemjwt.config.DatabaseConnection;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class ProyectoFEMJWT {

    public static void main(String[] args) {
        SpringApplication.run(ProyectoFEMJWT.class, args);
        System.out.println("==================================================");
        System.out.println("  SERVIDOR WEB FEM INICIADO: http://localhost:8080");
        System.out.println("==================================================");
        DatabaseConnection.testConnection();
    }
}