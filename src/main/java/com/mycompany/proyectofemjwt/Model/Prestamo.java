/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.proyectofemjwt.Model;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 *
 * @author Usuario
 */
public class Prestamo {

    private Integer idPrestamo;
    private Integer idEmpleado;
    private Integer idTipo;
    private BigDecimal monto;
    private Integer plazoMeses;
    private BigDecimal tasa;
    private BigDecimal cuotaMensual;
    private boolean descuentaNomina;
    private String estado;
    private LocalDate fechaSolicitud;
    private String nombreEmpleado;
    private String tipoPrestamoNombre;
    private String nombreTipoPrestamo;
    // En Model/Prestamo.java
    private boolean firmasEmpleado;
    private boolean firmasGerente;

    public boolean isFirmasEmpleado() {
        return firmasEmpleado;
    }

    public void setFirmasEmpleado(boolean firmasEmpleado) {
        this.firmasEmpleado = firmasEmpleado;
    }

    public boolean isFirmasGerente() {
        return firmasGerente;
    }

    public void setFirmasGerente(boolean firmasGerente) {
        this.firmasGerente = firmasGerente;
    }

    public Prestamo() {
        this.descuentaNomina = true;
        this.estado = "solicitado";
        this.fechaSolicitud = LocalDate.now();
    }

    public Prestamo(Integer idPrestamo, Integer idEmpleado, Integer idTipo, BigDecimal monto, Integer plazoMeses, BigDecimal tasa, BigDecimal cuotaMensual, boolean descuentaNomina, String estado, LocalDate fechaSolicitud, String nombreEmpleado, String tipoPrestamoNombre) {
        this.idPrestamo = idPrestamo;
        this.idEmpleado = idEmpleado;
        this.idTipo = idTipo;
        this.monto = monto;
        this.plazoMeses = plazoMeses;
        this.tasa = tasa;
        this.cuotaMensual = cuotaMensual;
        this.descuentaNomina = descuentaNomina;
        this.estado = estado;
        this.fechaSolicitud = fechaSolicitud;
        this.nombreEmpleado = nombreEmpleado;
        this.tipoPrestamoNombre = tipoPrestamoNombre;
    }

    public Integer getIdPrestamo() {
        return idPrestamo;
    }

    public void setIdPrestamo(Integer idPrestamo) {
        this.idPrestamo = idPrestamo;
    }

    public Integer getIdEmpleado() {
        return idEmpleado;
    }

    public void setIdEmpleado(Integer idEmpleado) {
        this.idEmpleado = idEmpleado;
    }

    public Integer getIdTipo() {
        return idTipo;
    }

    public void setIdTipo(Integer idTipo) {
        this.idTipo = idTipo;
    }

    public BigDecimal getMonto() {
        return monto;
    }

    public void setMonto(BigDecimal monto) {
        this.monto = monto;
    }

    public Integer getPlazoMeses() {
        return plazoMeses;
    }

    public void setPlazoMeses(Integer plazoMeses) {
        this.plazoMeses = plazoMeses;
    }

    public BigDecimal getTasa() {
        return tasa;
    }

    public void setTasa(BigDecimal tasa) {
        this.tasa = tasa;
    }

    public BigDecimal getCuotaMensual() {
        return cuotaMensual;
    }

    public void setCuotaMensual(BigDecimal cuotaMensual) {
        this.cuotaMensual = cuotaMensual;
    }

    public boolean isDescuentaNomina() {
        return descuentaNomina;
    }

    public void setDescuentaNomina(boolean descuentaNomina) {
        this.descuentaNomina = descuentaNomina;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public LocalDate getFechaSolicitud() {
        return fechaSolicitud;
    }

    public void setFechaSolicitud(LocalDate fechaSolicitud) {
        this.fechaSolicitud = fechaSolicitud;
    }

    public String getNombreEmpleado() {
        return nombreEmpleado;
    }

    public void setNombreEmpleado(String nombreEmpleado) {
        this.nombreEmpleado = nombreEmpleado;
    }

    public String getTipoPrestamoNombre() {
        return tipoPrestamoNombre;
    }

    public void setTipoPrestamoNombre(String tipoPrestamoNombre) {
        this.tipoPrestamoNombre = tipoPrestamoNombre;
    }

    @Override
    public String toString() {
        return "Préstamo #" + idPrestamo + " ($" + monto + " - " + estado + ")";
    }

    public String getNombreTipoPrestamo() {
        return nombreTipoPrestamo;
    }

    public void setNombreTipoPrestamo(String nombreTipoPrestamo) {
        this.nombreTipoPrestamo = nombreTipoPrestamo;
    }

}
