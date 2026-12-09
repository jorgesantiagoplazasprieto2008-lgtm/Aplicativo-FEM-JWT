/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.proyectofemjwt.controller;


import com.mycompany.proyectofemjwt.Model.PlanPago;
import com.mycompany.proyectofemjwt.Model.Prestamo;
import com.mycompany.proyectofemjwt.service.PrestamoService;
import com.mycompany.proyectofemjwt.service.PrestamoService.SimulacionPrestamo;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


/**
 *
 * @author Usuario
 */
@RestController
@RequestMapping("/api/prestamos")
public class PrestamoController {
    private final PrestamoService prestamoService;
    public PrestamoController(PrestamoService prestamoService) {
        this.prestamoService = prestamoService;
    }
    @GetMapping
    public List<Prestamo> listarTodos() {
        return prestamoService.listarTodos();
    }
    @GetMapping("/{id}")
    public ResponseEntity<Prestamo> buscarPorId(@PathVariable int id) {
        return ResponseEntity.ok(prestamoService.buscarPorId(id));
    }
    @GetMapping("/empleado/{idEmpleado}")
    public List<Prestamo> listarPorEmpleado(@PathVariable int idEmpleado) {
        return prestamoService.listarPorEmpleado(idEmpleado);
    }
     @GetMapping("/{id}/plan-pagos")
    public List<PlanPago> consultarPlanPagos(@PathVariable int id) {
        return prestamoService.consultarPlanPagos(id);
    }
     @PostMapping("/simular")
    public ResponseEntity<SimulacionPrestamo> simular(@RequestBody SolicitudPrestamoRequest req) {
        int idEmpleado = req.idEmpleado() != null ? req.idEmpleado() : 0;
        int idTipo = req.idTipo() != null ? req.idTipo() : 0;
        int plazoMeses = req.plazoMeses() != null ? req.plazoMeses() : 0;
        SimulacionPrestamo sim = prestamoService.simularPrestamo(idEmpleado, idTipo, req.monto(), plazoMeses);
        return ResponseEntity.ok(sim);
    }
      @PostMapping
    public ResponseEntity<Prestamo> solicitar(@RequestBody SolicitudPrestamoRequest req) {
        int idEmpleado = req.idEmpleado() != null ? req.idEmpleado() : 0;
        int idTipo = req.idTipo() != null ? req.idTipo() : 0;
        int plazoMeses = req.plazoMeses() != null ? req.plazoMeses() : 0;
        boolean descuentaNomina = req.descuentaNomina() == null || req.descuentaNomina();
        Prestamo creado = prestamoService.solicitarPrestamo(
                idEmpleado, idTipo, req.monto(), plazoMeses, descuentaNomina);
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }
    public record SolicitudPrestamoRequest(
            Integer idEmpleado,
            Integer idTipo,
            BigDecimal monto,
            Integer plazoMeses,
            Boolean descuentaNomina
    ) {}
}