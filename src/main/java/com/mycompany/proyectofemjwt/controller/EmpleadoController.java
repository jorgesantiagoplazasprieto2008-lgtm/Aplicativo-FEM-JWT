package com.mycompany.proyectofemjwt.controller;

import com.mycompany.proyectofemjwt.Model.Empleado;
import com.mycompany.proyectofemjwt.service.EmpleadoService;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.mycompany.proyectofemjwt.dao.*;

@RestController
@RequestMapping("/api/empleados")
public class EmpleadoController {

    private final EmpleadoService empleadoService;

    public EmpleadoController() {
        this.empleadoService = new EmpleadoService(
    new EmpleadoDAO(),
    new CargoDAO()
);
    }

    @GetMapping
    public List<Empleado> listar(
            @RequestParam(required = false) String criterio,
            @RequestParam(defaultValue = "false") boolean incluirInactivos) {
        return empleadoService.buscarEmpleados(criterio, incluirInactivos);
    }

    @PostMapping
    public ResponseEntity<Empleado> registrar(@RequestBody Empleado empleado) {
        Empleado creado = empleadoService.registrarEmpleado(empleado);
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Map<String, String>> actualizar(@PathVariable int id, @RequestBody Empleado empleado) {
        empleado.setIdEmpleado(id);
        empleadoService.actualizarEmpleado(empleado);
        return ResponseEntity.ok(Map.of("mensaje", "Empleado actualizado correctamente."));
    }

    @PatchMapping("/{id}/inactivar")
    public ResponseEntity<Map<String, String>> inactivar(@PathVariable int id) {
        empleadoService.inactivarEmpleado(id);
        return ResponseEntity.ok(Map.of("mensaje", "Empleado inactivado correctamente."));
    }
}