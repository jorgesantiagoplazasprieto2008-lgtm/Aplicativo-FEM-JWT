package com.mycompany.proyectofemjwt.dtos;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * DTO para la vista de firmas (firmas.html).
 * Incluye los datos del préstamo + el estado de las dos firmas,
 * que es lo que el frontend usa para pintar los puntos ●○.
 */
public class PrestamoFirma {

    private int idPrestamo;
    private String nombreEmpleado;
    private String nombreTipoPrestamo;
    private BigDecimal monto;
    private int plazoMeses;
    private BigDecimal cuotaMensual;
    private String estado;
    private LocalDate fechaSolicitud;

    // Estado de firmas (RF-18, RF-19, RF-20 / RN-08)
    private boolean firmasEmpleado;
    private boolean firmasGerente;

    // ===== getters / setters =====
    public int getIdPrestamo() { return idPrestamo; }
    public void setIdPrestamo(int idPrestamo) { this.idPrestamo = idPrestamo; }

    public String getNombreEmpleado() { return nombreEmpleado; }
    public void setNombreEmpleado(String nombreEmpleado) { this.nombreEmpleado = nombreEmpleado; }

    public String getNombreTipoPrestamo() { return nombreTipoPrestamo; }
    public void setNombreTipoPrestamo(String nombreTipoPrestamo) { this.nombreTipoPrestamo = nombreTipoPrestamo; }

    public BigDecimal getMonto() { return monto; }
    public void setMonto(BigDecimal monto) { this.monto = monto; }

    public int getPlazoMeses() { return plazoMeses; }
    public void setPlazoMeses(int plazoMeses) { this.plazoMeses = plazoMeses; }

    public BigDecimal getCuotaMensual() { return cuotaMensual; }
    public void setCuotaMensual(BigDecimal cuotaMensual) { this.cuotaMensual = cuotaMensual; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public LocalDate getFechaSolicitud() { return fechaSolicitud; }
    public void setFechaSolicitud(LocalDate fechaSolicitud) { this.fechaSolicitud = fechaSolicitud; }

    public boolean isFirmasEmpleado() { return firmasEmpleado; }
    public void setFirmasEmpleado(boolean firmasEmpleado) { this.firmasEmpleado = firmasEmpleado; }

    public boolean isFirmasGerente() { return firmasGerente; }
    public void setFirmasGerente(boolean firmasGerente) { this.firmasGerente = firmasGerente; }
}