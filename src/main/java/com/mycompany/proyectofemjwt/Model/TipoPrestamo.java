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
public class TipoPrestamo {

    private Integer IdTipo;
    private String nombre;
    private BigDecimal montoMax;
    private Integer plazoMax;
    private BigDecimal tasa;

    public TipoPrestamo() {
    }

    public TipoPrestamo(Integer IdTipo, String nombre, BigDecimal montoMax, Integer plazoMax, BigDecimal tasa) {
        this.IdTipo = IdTipo;
        this.nombre = nombre;
        this.montoMax = montoMax;
        this.plazoMax = plazoMax;
        this.tasa = tasa;
    }

    public Integer getIdTipo() {
        return IdTipo;
    }

    public void setIdTipo(Integer IdTipo) {
        this.IdTipo = IdTipo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public BigDecimal getMontoMax() {
        return montoMax;
    }

    public void setMontoMax(BigDecimal montoMax) {
        this.montoMax = montoMax;
    }

    public Integer getPlazoMax() {
        return plazoMax;
    }

    public void setPlazoMax(Integer plazoMax) {
        this.plazoMax = plazoMax;
    }

    public BigDecimal getTasa() {
        return tasa;
    }

    public void setTasa(BigDecimal tasa) {
        this.tasa = tasa;
    }
    
    @Override
    public String toString() {
        return nombre + " (Max: $" + montoMax + " | " + tasa + "% mes)";
    }
}
