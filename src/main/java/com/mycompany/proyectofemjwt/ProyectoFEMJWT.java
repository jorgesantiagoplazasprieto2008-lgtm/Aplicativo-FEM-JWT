/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.proyectofemjwt;

/**
 *
 * @author Usuario
 */
public class ProyectoFEMJWT {

    public static void main(String[] args) {
        System.out.println("==================================================");
        System.out.println("  INICIANDO SISTEMA FONDO DE EMPLEADOS FEM (SENA) ");
        System.out.println("==================================================");

        // 1. Probar carga de configuración
        com.mycompany.proyectofemjwt.config.AppConfig config = 
                com.mycompany.proyectofemjwt.config.AppConfig.getInstance();
        System.out.println("Driver configurado: " + config.getDbDriver());
        System.out.println("URL configurada:    " + config.getDbUrl());
        System.out.println("Modo WhatsApp:      " + config.getWhatsappProvider());
        System.out.println("Vigencia OTP:       " + config.getOtpVigenciaMinutos() + " minutos");
        System.out.println("Endeudamiento max:  " + (config.getEndeudamientoMaxPorcentaje() * 100) + "%");
        System.out.println("--------------------------------------------------");

        // 2. Probar conexión con la base de datos
        System.out.println("Probando conexión a la base de datos MySQL...");
        boolean conecto = com.mycompany.proyectofemjwt.config.DatabaseConnection.testConnection();
        if (conecto) {
            System.out.println("Estado BD: Conexión establecida correctamente.");
        } else {
            System.out.println("Estado BD: No se pudo conectar. Asegúrate de tener MySQL iniciado (XAMPP/Workbench) y haber ejecutado el script 'fem'.");
        }
        System.out.println("==================================================");
    }
}
