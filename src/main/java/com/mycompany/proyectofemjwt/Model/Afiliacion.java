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
public class Afiliacion {
    private Integer idAfiliacion;
    private Integer idEmpleado;
    private LocalDate fechaAfiliacion;
    private BigDecimal aporteMensual;
    private BigDecimal saldoAhorro;

    public Afiliacion() {
        this.saldoAhorro = BigDecimal.ZERO;
    }

    public Afiliacion(Integer idAfiliacion, Integer idEmpleado, LocalDate fechaAfiliacion, BigDecimal aporteMensual, BigDecimal saldoAhorro) {
        this.idAfiliacion = idAfiliacion;
        this.idEmpleado = idEmpleado;
        this.fechaAfiliacion = fechaAfiliacion;
        this.aporteMensual = aporteMensual;
        this.saldoAhorro = saldoAhorro;
    }

    public Integer getIdAfiliacion() {
        return idAfiliacion;
    }

    public void setIdAfiliacion(Integer idAfiliacion) {
        this.idAfiliacion = idAfiliacion;
    }

    public Integer getIdEmpleado() {
        return idEmpleado;
    }

    public void setIdEmpleado(Integer idEmpleado) {
        this.idEmpleado = idEmpleado;
    }

    public LocalDate getFechaAfiliacion() {
        return fechaAfiliacion;
    }

    public void setFechaAfiliacion(LocalDate fechaAfiliacion) {
        this.fechaAfiliacion = fechaAfiliacion;
    }

    public BigDecimal getAporteMensual() {
        return aporteMensual;
    }

    public void setAporteMensual(BigDecimal aporteMensual) {
        this.aporteMensual = aporteMensual;
    }

    public BigDecimal getSaldoAhorro() {
        return saldoAhorro;
    }

    public void setSaldoAhorro(BigDecimal saldoAhorro) {
        this.saldoAhorro = saldoAhorro;
    }
    
    @Override
    public String toString() {
        return "Afiliación #" + idAfiliacion + " (Aporte: $" + aporteMensual + " | Saldo: $" + saldoAhorro + ")";
    }
    
    
}
