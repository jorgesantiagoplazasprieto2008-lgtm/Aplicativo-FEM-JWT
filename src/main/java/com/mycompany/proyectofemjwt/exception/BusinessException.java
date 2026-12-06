package com.mycompany.proyectofemjwt.exception;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author Usuario
 */
public class BusinessException  extends RuntimeException {
    public BusinessException(String message) {
        super(message);
    }
    
     public BusinessException(String message, Throwable cause) {
        super(message, cause);
    }
}
