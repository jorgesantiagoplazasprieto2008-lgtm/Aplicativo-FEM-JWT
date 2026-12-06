package com.mycompany.proyectofemjwt.util;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Utilidad para formatear moneda (COP) y fechas en la interfaz gráfica y reportes PDF.
 */
public final class FormatoMoneda {

    private static final Locale LOCALE_CO = Locale.of("es", "CO");
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FORMATO_FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    private FormatoMoneda() {
    }

    /**
     * Formatea un BigDecimal en formato de moneda colombiana (ej. $ 1.500.000,00).
     */
    public static String formatearCOP(BigDecimal valor) {
        if (valor == null) {
            return "$ 0,00";
        }
        NumberFormat nf = NumberFormat.getCurrencyInstance(LOCALE_CO);
        return nf.format(valor);
    }

    /**
     * Formatea una fecha LocalDate a dd/MM/yyyy.
     */
    public static String formatearFecha(LocalDate fecha) {
        return fecha != null ? fecha.format(FORMATO_FECHA) : "";
    }

    /**
     * Formatea una fecha y hora LocalDateTime a dd/MM/yyyy HH:mm:ss.
     */
    public static String formatearFechaHora(LocalDateTime fechaHora) {
        return fechaHora != null ? fechaHora.format(FORMATO_FECHA_HORA) : "";
    }
    
    public static String formatear(BigDecimal valor) {

        if (valor == null) {
            return "$ 0";
        }

        NumberFormat formato = NumberFormat.getCurrencyInstance(
            new Locale("es", "CO")
        );

        return formato.format(valor);
    }

}