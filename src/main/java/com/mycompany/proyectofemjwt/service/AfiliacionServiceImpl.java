/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.proyectofemjwt.service;

import com.mycompany.proyectofemjwt.DAO.AfiliacionDAO;
import com.mycompany.proyectofemjwt.DAO.AfiliacionDAOImpl;
import com.mycompany.proyectofemjwt.Model.Afiliacion;
import com.mycompany.proyectofemjwt.Model.EstadoCuenta;
import com.mycompany.proyectofemjwt.Model.Prestamo;
import com.mycompany.proyectofemjwt.exception.BusinessException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 *
 * @author Usuario
 */
@Service
public class AfiliacionServiceImpl implements AfiliacionService {

    private static final Pattern PATRON_PERIODO = Pattern.compile("^\\d{4}-(0[1-9]|1[0-2])$");
    private final AfiliacionDAO afiliacionDAO;

    @Autowired
    public AfiliacionServiceImpl() {
        this.afiliacionDAO = new AfiliacionDAOImpl();
    }

    public AfiliacionServiceImpl(AfiliacionDAO afiliacionDAO) {
        this.afiliacionDAO = afiliacionDAO;
    }
    
    //METODOS AUXILIARES ORIGINALES
    private Afiliacion obtenerAfiliacionValida(int idEmpleado) throws BusinessException {
        return afiliacionDAO.buscarPorEmpleado(idEmpleado).orElseThrow(() -> new BusinessException("El empleado no se encuentra afiliado al fondo."));
    }

    private void validarPeriodo(String periodo) throws BusinessException {
        if (periodo == null || !PATRON_PERIODO.matcher(periodo.trim()).matches()) {
            throw new BusinessException("El período debe tener el formato YYYY-MM (por ejemplo: 2026-12).");
        }
    }
    //-------------------------------------------//
    
    @Override
    public Afiliacion afiliarEmpleado(int idEmpleado, BigDecimal aporteMensual, LocalDate fechaAfiliacion) throws BusinessException {
        if (idEmpleado <= 0) {
            throw new BusinessException("El identificador del empleado no es válido.");
        }
        if (aporteMensual == null || aporteMensual.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("El aporte mensual debe ser mayor a cero.");
        }

        LocalDate fecha = (fechaAfiliacion != null) ? fechaAfiliacion : LocalDate.now();
        if (fecha.isAfter(LocalDate.now())) {
            throw new BusinessException("La fecha de afiliación no puede ser posterior a la fecha actual.");
        }

        if (!afiliacionDAO.existeEmpleadoActivoProvisional(idEmpleado)) {
            throw new BusinessException("El empleado no existe o se encuentra inactivo. Solo se pueden afiliar empleados activos.");
        }

        if (afiliacionDAO.buscarPorEmpleado(idEmpleado).isPresent()) {
            throw new BusinessException("El empleado ya se encuentra afiliado al Fondo de Empleados FEM.");
        }
        Afiliacion nueva = new Afiliacion();
        nueva.setIdEmpleado(idEmpleado);
        nueva.setFechaAfiliacion(fecha);
        nueva.setAporteMensual(aporteMensual);
        nueva.setSaldoAhorro(BigDecimal.ZERO);

        afiliacionDAO.guardar(nueva);
        return nueva;
    }

    @Override
    public Afiliacion registrarAporteMensual(int idEmpleado, String periodo) throws BusinessException {
        Afiliacion afiliacion = obtenerAfiliacionValida(idEmpleado);
        return registrarAporteMensual(idEmpleado, periodo, afiliacion.getAporteMensual());
    }
    
    @Override 
    public Afiliacion registrarAporteMensual(int idEmpleado, String periodo, BigDecimal montoAporte) throws BusinessException {
        validarPeriodo(periodo);
        
        if (montoAporte == null || montoAporte.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("El valor del aporte mensual debe ser mayor a cero.");
        }
        
        if (!afiliacionDAO.existeEmpleadoActivoProvisional(idEmpleado)) {
            throw new BusinessException("No se pueden registrar aportes para un empleado inactivo o inexistente.");
        }
        
        Afiliacion afiliacion = obtenerAfiliacionValida(idEmpleado);
        
        afiliacionDAO.sumarAporteASaldo(afiliacion.getIdAfiliacion(), montoAporte);
        
        String concepto = "Aporte mensual fondo de empleados (" + periodo + ")";
        afiliacionDAO.registrarmovimientoAporteProvisional(idEmpleado, periodo, concepto, montoAporte);
        
        return afiliacionDAO.buscarPorId(afiliacion.getIdAfiliacion()).orElse(afiliacion);
    }
    
    @Override
    public void actualizarAporteMensual(int idEmpleado, BigDecimal nuevoAporte) throws BusinessException {
        if (nuevoAporte == null || nuevoAporte.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("El nuevo aporte mensual debe ser mayor a cero.");
        }
        
        Afiliacion afiliacion = obtenerAfiliacionValida(idEmpleado);
        afiliacionDAO.actualizarAporteMensual(afiliacion.getIdAfiliacion(), nuevoAporte);
    }
    
    @Override 
    public EstadoCuenta consultarEstadoCuenta(int idEmpleado) throws BusinessException {
        Afiliacion afiliacion = obtenerAfiliacionValida(idEmpleado);
        
        List<Prestamo> prestamosVigentes = afiliacionDAO.listadoPrestamosVigentesProvisional(idEmpleado);
        
        BigDecimal totalCuotas = prestamosVigentes.stream().map(Prestamo::getCuotaMensual).filter(c -> c != null).reduce(BigDecimal.ZERO, BigDecimal::add);
        
        BigDecimal compromisoTotal = afiliacion.getAporteMensual().add(totalCuotas);
        
        return new EstadoCuenta(afiliacion, prestamosVigentes, totalCuotas, compromisoTotal);
    }
    
    @Override
    public Optional<Afiliacion> buscarPorEmpleado(int idEmpleado) {
        return afiliacionDAO.buscarPorEmpleado(idEmpleado);
    }
    
    @Override
    public List<Afiliacion> listarTodas() {
        return afiliacionDAO.listarTodas();
    }       
}   

