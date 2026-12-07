/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.mycompany.proyectofemjwt.service;

import com.mycompany.proyectofemjwt.Model.Afiliacion;
import com.mycompany.proyectofemjwt.Model.EstadoCuenta;
import com.mycompany.proyectofemjwt.exception.BusinessException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 *
 * @author Usuario
 */
public interface AfiliacionService {
    
    Afiliacion afiliarEmpleado(int idEmpleado, BigDecimal aporteMensual, LocalDate fechaAfiliacion) throws BusinessException;
    
    Afiliacion registrarAporteMensual(int idEmpleado, String periodo) throws BusinessException;
    
    Afiliacion registrarAporteMensual(int idEmpleado, String periodo, BigDecimal montoAporte) throws BusinessException;
    
    void actualizarAporteMensual(int idEmpleado, BigDecimal nuevoAporte) throws BusinessException;
    
    EstadoCuenta consultarEstadoCuenta(int idEmpleado) throws BusinessException;
    
    Optional<Afiliacion> buscarPorEmpleado(int idEmplado);
    
    List<Afiliacion> listarTodas();
}
