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
public class DescuentoNomina {
    private Integer idDescuento;
    private Integer idEmpleado;
    private Integer idPrestamo;
    private String periodo;
    private String concepto;
    private BigDecimal valor;
    private String nombreEmpleado;
    private String documentoEmpleado;
    private BigDecimal cuotaMensual;

    public DescuentoNomina() {
    }

    public DescuentoNomina(Integer idDescuento, Integer idEmpleado, Integer idPrestamo, String periodo, String concepto, BigDecimal valor, String nombreEmpleado, String documentoEmpleado, BigDecimal cuotaMensual) {
        this.idDescuento = idDescuento;
        this.idEmpleado = idEmpleado;
        this.idPrestamo = idPrestamo;
        this.periodo = periodo;
        this.concepto = concepto;
        this.valor = valor;
        this.nombreEmpleado = nombreEmpleado;
        this.documentoEmpleado = documentoEmpleado;
        this.cuotaMensual = cuotaMensual;
    }

    

    public BigDecimal getCuotaMensual() {
        return cuotaMensual;
    }

    public void setCuotaMensual(BigDecimal cuotaMensual) {
        this.cuotaMensual = cuotaMensual;
    }
    
    

    public Integer getIdDescuento() {
        return idDescuento;
    }

    public void setIdDescuento(Integer idDescuento) {
        this.idDescuento = idDescuento;
    }

    public Integer getIdEmpleado() {
        return idEmpleado;
    }

    public void setIdEmpleado(Integer idEmpleado) {
        this.idEmpleado = idEmpleado;
    }

    public Integer getIdPrestamo() {
        return idPrestamo;
    }

    public void setIdPrestamo(Integer idPrestamo) {
        this.idPrestamo = idPrestamo;
    }

    public String getPeriodo() {
        return periodo;
    }

    public void setPeriodo(String periodo) {
        this.periodo = periodo;
    }

    public String getConcepto() {
        return concepto;
    }

    public void setConcepto(String concepto) {
        this.concepto = concepto;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public void setValor(BigDecimal valor) {
        this.valor = valor;
    }

    public String getNombreEmpleado() {
        return nombreEmpleado;
    }

    public void setNombreEmpleado(String nombreEmpleado) {
        this.nombreEmpleado = nombreEmpleado;
    }

    public String getDocumentoEmpleado() {
        return documentoEmpleado;
    }

    public void setDocumentoEmpleado(String documentoEmpleado) {
        this.documentoEmpleado = documentoEmpleado;
    }
    
    @Override
    public String toString() {
        return "Descuento [" + periodo + "]: " + concepto + " - $" + valor;
    }
    
}
