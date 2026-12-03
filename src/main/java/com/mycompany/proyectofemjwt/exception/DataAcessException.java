package com.mycompany.proyectofemjwt.exception;

/**
 * Excepción no verificada para errores en la capa de acceso a datos (DAO/JDBC).
 */
public class DataAcessException extends RuntimeException {

    public DataAcessException(String message) {
        super(message);
    }

    public DataAcessException(String message, Throwable cause) {
        super(message, cause);
    }
}