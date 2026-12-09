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
public class Empleado {
    private Integer idEmpleado;
    private String documento;
    private String nombres;
    private String apellidos;
    private String celular;
    private String correo;
    private String direccion;
    private LocalDate fechaNacimiento;
    private Integer cargoId;
    private BigDecimal salario;
    private boolean activo;
    
    //Atributo auxiliar para visualización del cargo sin necesidad de consultar la DB nuevamente
    private String nombreCargo;

    public Empleado() {
    }
    
    public Empleado(Integer idEmpleado, String documento, String nombres, String apellidos, String celular, String correo, String direccion, LocalDate fechaNacimiento, Integer cargoId, BigDecimal salario, boolean activo, String nombreCargo) {
        this.idEmpleado = idEmpleado;
        this.documento = documento;
        this.nombres = nombres;
        this.apellidos = apellidos;
        this.celular = celular;
        this.correo = correo;
        this.direccion = direccion;
        this.fechaNacimiento = fechaNacimiento;
        this.cargoId = cargoId;
        this.salario = salario;
        this.activo = activo;
        this.nombreCargo = nombreCargo;
    }

    public Integer getIdEmpleado() {
        return idEmpleado;
    }

    public void setIdEmpleado(Integer idEmpleado) {
        this.idEmpleado = idEmpleado;
    }

    public String getDocumento() {
        return documento;
    }

    public void setDocumento(String documento) {
        this.documento = documento;
    }

    public String getNombres() {
        return nombres;
    }

    public void setNombres(String nombres) {
        this.nombres = nombres;
    }

    public String getApellidos() {
        return apellidos;
    }

    public void setApellidos(String apellidos) {
        this.apellidos = apellidos;
    }

    public String getCelular() {
        return celular;
    }

    public void setCelular(String celular) {
        this.celular = celular;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public LocalDate getFechaNacimiento() {
        return fechaNacimiento;
    }

    public void setFechaNacimiento(LocalDate fechaNacimiento) {
        this.fechaNacimiento = fechaNacimiento;
    }

    public Integer getCargoId() {
        return cargoId;
    }

    public void setCargoId(Integer cargoId) {
        this.cargoId = cargoId;
    }

    public BigDecimal getSalario() {
        return salario;
    }

    public void setSalario(BigDecimal salario) {
        this.salario = salario;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    public String getNombreCargo() {
        return nombreCargo;
    }

    public void setNombreCargo(String nombreCargo) {
        this.nombreCargo = nombreCargo;
    }
    
    
    //Metodos auxiliares para visualización 
    public String getNombreCompleto() {
        return nombres + " " + apellidos;
    }
    
    @Override 
    public String toString() {
        return getNombreCompleto() + " (" + documento + ")";
    }
            
}
