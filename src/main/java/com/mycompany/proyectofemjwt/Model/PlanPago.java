/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.proyectofemjwt.Model;

import java.math.BigDecimal;

/**
 *
 * @author Usuario
 */
public class PlanPago {
    private Integer idPlan;
    private Integer idPrestamo;
    private Integer numeroCuota;
    private BigDecimal valorCuota;
    private BigDecimal interes;
    private BigDecimal abonoCapital;
    private BigDecimal saldoRestante;

    public PlanPago() {
    }

    public PlanPago(Integer idPlan, Integer idPrestamo, Integer numeroCuota, BigDecimal valorCuota, BigDecimal interes, BigDecimal abonoCapital, BigDecimal saldoRestante) {
        this.idPlan = idPlan;
        this.idPrestamo = idPrestamo;
        this.numeroCuota = numeroCuota;
        this.valorCuota = valorCuota;
        this.interes = interes;
        this.abonoCapital = abonoCapital;
        this.saldoRestante = saldoRestante;
    }

    public Integer getIdPlan() {
        return idPlan;
    }

    public void setIdPlan(Integer idPlan) {
        this.idPlan = idPlan;
    }

    public Integer getIdPrestamo() {
        return idPrestamo;
    }

    public void setIdPrestamo(Integer idPrestamo) {
        this.idPrestamo = idPrestamo;
    }

    public Integer getNumeroCuota() {
        return numeroCuota;
    }

    public void setNumeroCuota(Integer numeroCuota) {
        this.numeroCuota = numeroCuota;
    }

    public BigDecimal getValorCuota() {
        return valorCuota;
    }

    public void setValorCuota(BigDecimal valorCuota) {
        this.valorCuota = valorCuota;
    }

    public BigDecimal getInteres() {
        return interes;
    }

    public void setInteres(BigDecimal interes) {
        this.interes = interes;
    }

    public BigDecimal getAbonoCapital() {
        return abonoCapital;
    }

    public void setAbonoCapital(BigDecimal abonoCapital) {
        this.abonoCapital = abonoCapital;
    }

    public BigDecimal getSaldoRestante() {
        return saldoRestante;
    }

    public void setSaldoRestante(BigDecimal saldoRestante) {
        this.saldoRestante = saldoRestante;
    }
    
    
     @Override
    public String toString() {
        return "Cuota " + numeroCuota + ": Cuota=$" + valorCuota + " (Int=$" + interes + ", Cap=$" + abonoCapital + ", Saldo=$" + saldoRestante + ")";
    }
}

