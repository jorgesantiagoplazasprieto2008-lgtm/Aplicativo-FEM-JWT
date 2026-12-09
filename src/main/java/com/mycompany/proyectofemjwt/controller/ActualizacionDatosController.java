/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.proyectofemjwt.controller;

import com.mycompany.proyectofemjwt.Model.Empleado;
import com.mycompany.proyectofemjwt.service.ActualizacionDatosService;
import com.mycompany.proyectofemjwt.service.ActualizacionDatosService.EstadoActualizacion;
import java.util.Map;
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
@RequestMapping("/api/empleados/{id}/actualizacion")
public class ActualizacionDatosController {

    private final ActualizacionDatosService actualizacionDatosService;

    public ActualizacionDatosController(ActualizacionDatosService actualizacionDatosService) {
        this.actualizacionDatosService = actualizacionDatosService;
    }

    @PostMapping("/solicitar")
    public ResponseEntity<Map<String, String>> solicitar(
            @PathVariable int id,
            @RequestBody Empleado nuevosDatos) {
        String mensaje = actualizacionDatosService.solicitarActualizacion(id, nuevosDatos);
        return ResponseEntity.ok(Map.of(
                "mensaje", "Cambio pendiente de firma. " + mensaje,
                "estado", "pendiente"
        ));
    }

    @PostMapping("/reenviar-otp")
    public ResponseEntity<Map<String, String>> reenviar(@PathVariable int id) {
        String mensaje = actualizacionDatosService.reenviarCodigoOtp(id);
        return ResponseEntity.ok(Map.of("mensaje", mensaje));
    }

    @PostMapping("/confirmar")
    public ResponseEntity<Map<String, String>> confirmar(
            @PathVariable int id,
            @RequestBody Map<String, String> body) {
        String codigo = body != null ? body.get("codigo") : null;
        String mensaje = actualizacionDatosService.confirmarActualizacion(id, codigo);
        return ResponseEntity.ok(Map.of("mensaje", mensaje));
    }

    @GetMapping
    public ResponseEntity<EstadoActualizacion> consultarEstado(@PathVariable int id) {
        return ResponseEntity.ok(actualizacionDatosService.consultarEstado(id));
    }
}
