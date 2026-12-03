package com.mycompany.proyectofemjwt.util;

import java.security.SecureRandom;
import java.time.LocalDateTime;

/**
 * Utilidad para la generación y validación de vigencia de códigos OTP (WhatsApp).
 * Cumple con RN-06: aleatorio de 6 dígitos y expiración por tiempo.
 */
public final class OtpGenerator {

    private static final SecureRandom RANDOM = new SecureRandom();

    private OtpGenerator() {
    }

    /**
     * Genera un código numérico aleatorio de exactamente 6 dígitos (ej. "048291").
     *
     * @return Código OTP de 6 caracteres.
     */
    public static String generarCodigo6Digitos() {
        int numero = RANDOM.nextInt(1_000_000);
        return String.format("%06d", numero);
    }

    /**
     * Verifica si un código OTP ha expirado respecto a la fecha/hora de envío.
     *
     * @param enviadoEl Fecha y hora en que se generó/envió el código.
     * @param vigenciaMinutos Minutos máximos de validez (por defecto 10).
     * @return true si ya superó el tiempo de vigencia o la fecha es nula; false si sigue vigente.
     */
    public static boolean estaVencido(LocalDateTime enviadoEl, int vigenciaMinutos) {
        if (enviadoEl == null) {
            return true;
        }
        LocalDateTime limite = enviadoEl.plusMinutes(vigenciaMinutos);
        return LocalDateTime.now().isAfter(limite);
    }
}