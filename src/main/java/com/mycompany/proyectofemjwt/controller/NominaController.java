/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.proyectofemjwt.controller;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import com.mycompany.proyectofemjwt.service.NominaService;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 *
 * @author Dilan
 */
@RestController
@RequestMapping("/api/nomina")
public class NominaController {
    
    private final NominaService nominaSerice;

    public NominaController(NominaService nominaSerice) {
        this.nominaSerice = nominaSerice;
    }
    
    @PostMapping("/generar")
    public ResponseEntity<Map<String, Object>> generar (@RequestParam String periodo){
        return ResponseEntity.ok(nominaSerice.generarDescuentosPeriodo(periodo));
    }
    
    @GetMapping("/reporte")
    public ResponseEntity<Map<String, Object>> reportePeriodo(@RequestParam String periodo){
        return ResponseEntity.ok(nominaSerice.obtenerReportePeriodo(periodo));
    }
    
    @GetMapping("/reporte-prestamos")
    public List<Map<String, Object>> reportePrestamos() {
        return nominaSerice.obtenerReportePrestamo();
    }
    
}
