/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.mycompany.proyectofemjwt.DAO;

import com.mycompany.proyectofemjwt.Model.Afiliacion;
import com.mycompany.proyectofemjwt.Model.Prestamo;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 *
 * @author Usuario
 */
public interface AfiliacionDAO {
    
    void guardar (Afiliacion afiliacion);
    
        
    Optional<Afiliacion> buscarPorId(int idAfiliacion);
    //lISTADO EN BASE AL EMPLEADO | filtro para empleado especifico
    Optional<Afiliacion> buscarPorEmpleado(int idEmpleado);    
    
    List<Afiliacion> listarTodas();
    
    void actualizarAporteMensual(int idAfiliacion, BigDecimal nuevoAporte);
    
    void sumarAporteASaldo(int idAfiliacion, BigDecimal montoAporte);
    
    //Metodos momentaneos
    
    @Deprecated(forRemoval = true)
    boolean existeEmpleadoActivoProvisional(int idEmpleado);
    
    @Deprecated(forRemoval = true)
    void registrarmovimientoAporteProvisional(int idEmpleado, String periodo, String concepto, BigDecimal valor);
    
    @Deprecated(forRemoval = true)
    List<Prestamo> listadoPrestamosVigentesProvisional(int idEmpleado);    
    
    
}
