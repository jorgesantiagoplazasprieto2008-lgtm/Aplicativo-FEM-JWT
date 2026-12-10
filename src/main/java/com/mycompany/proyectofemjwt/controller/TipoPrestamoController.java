/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.proyectofemjwt.controller;

import com.mycompany.proyectofemjwt.Model.TipoPrestamo;
import com.mycompany.proyectofemjwt.service.TipoPrestamoService;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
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
@RequestMapping("/api/tipos-prestamo")
public class TipoPrestamoController {    
    private final TipoPrestamoService tipoPrestamoService;
    public TipoPrestamoController(TipoPrestamoService tipoPrestamoService) {
        this.tipoPrestamoService = tipoPrestamoService;
    }
    @GetMapping
    public List<TipoPrestamo> listarTodos() {
        return tipoPrestamoService.listarTodos();
    }
    @GetMapping("/{id}")
    public ResponseEntity<TipoPrestamo> buscarPorId(@PathVariable int id) {
        return ResponseEntity.ok(tipoPrestamoService.buscarPorId(id));
    }
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<TipoPrestamo> registrar(@RequestBody TipoPrestamo tipo) {
        TipoPrestamo creado = tipoPrestamoService.registrar(tipo);
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<TipoPrestamo> actualizarParametros(
            @PathVariable int id,
            @RequestBody ActualizarTipoRequest req) {
        TipoPrestamo actualizado = tipoPrestamoService.actualizarParametros(
                id, req.nombre(), req.montoMax(), req.plazoMax(), req.tasa());
        return ResponseEntity.ok(actualizado);
    }
    
    public record ActualizarTipoRequest(String nombre, BigDecimal montoMax, Integer plazoMax, BigDecimal tasa) {}
}

