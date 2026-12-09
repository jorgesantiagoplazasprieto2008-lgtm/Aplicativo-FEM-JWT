/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.proyectofemjwt.service;

import com.mycompany.proyectofemjwt.DAO.AfiliacionDAO;
import com.mycompany.proyectofemjwt.DAO.PlanPagoDAO;
import com.mycompany.proyectofemjwt.DAO.TipoPrestamoDAO;
import com.mycompany.proyectofemjwt.Model.Afiliacion;
import com.mycompany.proyectofemjwt.Model.Empleado;
import com.mycompany.proyectofemjwt.Model.PlanPago;
import com.mycompany.proyectofemjwt.Model.Prestamo;
import com.mycompany.proyectofemjwt.Model.TipoPrestamo;
import com.mycompany.proyectofemjwt.config.AppConfig;
import com.mycompany.proyectofemjwt.dao.EmpleadoDAO;
import com.mycompany.proyectofemjwt.dao.PrestamoDAO;
import com.mycompany.proyectofemjwt.exception.BusinessException;
import com.mycompany.proyectofemjwt.util.AmortizacionCalculadora;
import com.mycompany.proyectofemjwt.util.FormatoMoneda;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 *
 * @author Usuario
 */
@Service
public class PrestamoService {

    private final PrestamoDAO prestamoDAO;
    private final TipoPrestamoDAO tipoPrestamoDAO;
    private final PlanPagoDAO planPagoDAO;
    private final EmpleadoDAO empleadoDAO;
    private final AfiliacionDAO afiliacionDAO;
    
    //Clase extra de ayuda para guardar el préstamo
    public record SimulacionPrestamo(
            String nombreEmpleado,
            TipoPrestamo tipoPrestamo,
            BigDecimal monto,
            int plazoMeses,
            BigDecimal tasa,
            BigDecimal cuotaMensual,
            BigDecimal salarioEmpleado,
            BigDecimal aporteMensual,
            BigDecimal cuotasVigentesActuales,
            BigDecimal compromisoTotalConNuevo,
            BigDecimal limiteEndeudamiento,
            List<PlanPago> planPagos
    ) {}
    
    public PrestamoService(PrestamoDAO prestamoDAO,TipoPrestamoDAO tipoPrestamoDAO, PlanPagoDAO planPagoDAO,EmpleadoDAO empleadoDAO,AfiliacionDAO afiliacionDAO) {
        this.prestamoDAO = prestamoDAO;
        this.tipoPrestamoDAO = tipoPrestamoDAO;
        this.planPagoDAO = planPagoDAO;
        this.empleadoDAO = empleadoDAO;
        this.afiliacionDAO = afiliacionDAO;
    }
    
    public SimulacionPrestamo simularPrestamo(int idEmpleado, int idTipo, BigDecimal monto, int plazoMeses) {
        if (idEmpleado <= 0) {
            throw new BusinessException("Debe seleccionar un empleado válido.");
        }
        if (idTipo <= 0) {
            throw new BusinessException("Debe seleccionar un tipo de préstamo válido.");
        }
        if (monto == null || monto.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("El monto solicitado debe ser mayor a cero.");
        }
        if (plazoMeses <= 0) {
            throw new BusinessException("El plazo en meses debe ser mayor a cero.");
        }
        
        Empleado empleado = empleadoDAO.buscarPorId(idEmpleado)
                .orElseThrow(() -> new BusinessException("No existe un empleado con ID: " + idEmpleado));
        if (!empleado.isActivo()) {
            throw new BusinessException("El empleado se encuentra inactivo y no puede solicitar préstamos.");
        }
        Afiliacion afiliacion = afiliacionDAO.buscarPorEmpleado(idEmpleado).orElseThrow(() -> new BusinessException("El empleado " + empleado.getNombreCompleto() + " no está afiliado al fondo (RN-02)."));                 
        
        TipoPrestamo tipo = tipoPrestamoDAO.buscarPorId(idTipo)
                .orElseThrow(() -> new BusinessException("No existe el tipo de préstamo seleccionado."));
        if (monto.compareTo(tipo.getMontoMax()) > 0) {
            throw new BusinessException("El monto solicitado (" + FormatoMoneda.formatearCOP(monto)
                    + ") supera el máximo permitido para " + tipo.getNombre()
                    + " (" + FormatoMoneda.formatearCOP(tipo.getMontoMax()) + ").");
        }
        if (plazoMeses > tipo.getPlazoMax()) {
            throw new BusinessException("El plazo solicitado (" + plazoMeses + " meses) supera el máximo permitido para "
                    + tipo.getNombre() + " (" + tipo.getPlazoMax() + " meses).");
        }
        
        BigDecimal cuotaMensual = AmortizacionCalculadora.calcularCuotaMensual(monto, tipo.getTasa(), plazoMeses);
        List<PlanPago> planPagos = AmortizacionCalculadora.generarPlanPagos(null, monto, tipo.getTasa(), plazoMeses);
        
        BigDecimal cuotasVigentes = prestamoDAO.listarVigentesPorEmpleado(idEmpleado).stream()
                .map(Prestamo::getCuotaMensual)
                .filter(c -> c != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal porcentajeMax = BigDecimal.valueOf(AppConfig.getInstance().getEndeudamientoMaxPorcentaje());
        BigDecimal limiteEndeudamiento = empleado.getSalario().multiply(porcentajeMax);
        BigDecimal compromisoTotal = afiliacion.getAporteMensual().add(cuotasVigentes).add(cuotaMensual);
        if (compromisoTotal.compareTo(limiteEndeudamiento) > 0) {
            throw new BusinessException("Capacidad de endeudamiento excedida (RN-05). El compromiso mensual total ("
                    + FormatoMoneda.formatearCOP(compromisoTotal)
                    + ") supera el límite permitido ("
                    + FormatoMoneda.formatearCOP(limiteEndeudamiento) + ").");
        }
        return new SimulacionPrestamo(
                empleado.getNombreCompleto(),
                tipo,
                monto,
                plazoMeses,
                tipo.getTasa(),
                cuotaMensual,
                empleado.getSalario(),
                afiliacion.getAporteMensual(),
                cuotasVigentes,
                compromisoTotal,
                limiteEndeudamiento,
                planPagos);
    }
    public Prestamo solicitarPrestamo(int idEmpleado, int idTipo, BigDecimal monto,
                                      int plazoMeses, boolean descuentaNomina) {
        SimulacionPrestamo sim = simularPrestamo(idEmpleado, idTipo, monto, plazoMeses);
        Prestamo prestamo = new Prestamo();
        prestamo.setIdEmpleado(idEmpleado);
        prestamo.setIdTipo(idTipo);
        prestamo.setMonto(monto);
        prestamo.setPlazoMeses(plazoMeses);
        prestamo.setTasa(sim.tasa());
        prestamo.setCuotaMensual(sim.cuotaMensual());
        prestamo.setDescuentaNomina(descuentaNomina);
        prestamo.setEstado("solicitado"); // RN-08: Solo pasa a 'aprobado' tras doble firma OTP
        prestamo.setFechaSolicitud(LocalDate.now());
        prestamo.setNombreEmpleado(sim.nombreEmpleado());
        prestamo.setNombreTipoPrestamo(sim.tipoPrestamo().getNombre());
        prestamo.setTipoPrestamoNombre(sim.tipoPrestamo().getNombre());
        Prestamo guardado = prestamoDAO.insertar(prestamo);
        planPagoDAO.insertarLote(guardado.getIdPrestamo(), sim.planPagos());
        return guardado;
    }
    public List<PlanPago> consultarPlanPagos(int idPrestamo) {
        prestamoDAO.buscarPorId(idPrestamo)
                .orElseThrow(() -> new BusinessException("No se encontró el préstamo con ID: " + idPrestamo));
        return planPagoDAO.listarPorPrestamo(idPrestamo);
    }
    public List<Prestamo> listarTodos() {
        return prestamoDAO.listarTodos();
    }
    public List<Prestamo> listarPorEmpleado(int idEmpleado) {
        return prestamoDAO.listarPorEmpleado(idEmpleado);
    }
    public Prestamo buscarPorId(int idPrestamo) {
        return prestamoDAO.buscarPorId(idPrestamo)
                .orElseThrow(() -> new BusinessException("No se encontró el préstamo con ID: " + idPrestamo));
    }
}
