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
public class Cargo {
    private Integer idCargo;
    private String nombre;
    private BigDecimal salario;
    
    
    public Cargo() {        
    }

    public Cargo(Integer idCargo, String nombre, BigDecimal salario) {
        this.idCargo = idCargo;
        this.nombre = nombre;
        this.salario = salario;
    }

    public Integer getIdCargo() {
        return idCargo;
    }

    public void setIdCargo(Integer idCargo) {
        this.idCargo = idCargo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public BigDecimal getSalario() {
        return salario;
    }

    public void setSalario(BigDecimal salario) {
        this.salario = salario;
    }
    
    @Override
    public String toString() {
        return nombre + " ($" + salario + ")";
    }
}
