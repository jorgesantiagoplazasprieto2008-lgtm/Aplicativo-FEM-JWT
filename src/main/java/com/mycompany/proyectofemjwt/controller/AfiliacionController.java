/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.proyectofemjwt.controller;

import com.mycompany.proyectofemjwt.Model.Afiliacion;
import com.mycompany.proyectofemjwt.Model.EstadoCuenta;
import com.mycompany.proyectofemjwt.exception.BusinessException;
import com.mycompany.proyectofemjwt.service.AfiliacionService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 *
 * @author Usuario
 */
@RestController
@RequestMapping("/api/afiliaciones")
public class AfiliacionController {
    
    private final AfiliacionService afiliacionService;
    //Objetos de entrada JSON o DTOs
    public record AfiliarRequest(Integer idEmpleado, BigDecimal aporteMensual, LocalDate fechaAfiliacion) {}
    public record RegistrarAporteRequest(String periodo, BigDecimal montoAporte) {}
    public record ActualizarAporteRequest(BigDecimal nuevoAporte) {}
    //----------------------------------------------------------------------------------------------------------------------
    
    public AfiliacionController(AfiliacionService afiliacionService) {
        this.afiliacionService = afiliacionService;
    }
    
    @GetMapping
    public List<Afiliacion> listarTodas() {
        return afiliacionService.listarTodas();
    }
    
    @PostMapping
    public ResponseEntity<Afiliacion> afiliar(@RequestBody AfiliarRequest req) throws  BusinessException {
        int idEmpleado = req.idEmpleado() != null ? req.idEmpleado() : 0;
        Afiliacion creada = afiliacionService.afiliarEmpleado(idEmpleado, req.aporteMensual(), req.fechaAfiliacion());
        return ResponseEntity.status(HttpStatus.CREATED).body(creada);
    }
    
    @PostMapping("/{idEmpleado}/aportes")
    public ResponseEntity<Afiliacion> registrarAporte( @PathVariable int idEmpleado, @RequestBody RegistrarAporteRequest req) throws BusinessException{
        Afiliacion actualizada = (req.montoAporte() != null) ? afiliacionService.registrarAporteMensual(idEmpleado, req.periodo(), req.montoAporte()) : afiliacionService.registrarAporteMensual(idEmpleado, req.periodo());
        return ResponseEntity.ok(actualizada);
    }
    
    @PutMapping("/{idEmpleado}/aporte-mensual")
    public ResponseEntity<Void> actualizarAporteMensual(@PathVariable int idEmpleado, @RequestBody ActualizarAporteRequest req) throws BusinessException {
        afiliacionService.actualizarAporteMensual(idEmpleado, req.nuevoAporte());
        return ResponseEntity.noContent().build();
    }
    
    @GetMapping("/{idEmpleado}/estado-cuenta")
    public ResponseEntity<EstadoCuenta> consultarEstadoCuenta(@PathVariable int idEmpleado) throws BusinessException {
        return ResponseEntity.ok(afiliacionService.consultarEstadoCuenta(idEmpleado));        
    }
}
