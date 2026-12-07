package com.mycompany.proyectofemjwt.controller;

import com.mycompany.proyectofemjwt.Model.Empleado;
import com.mycompany.proyectofemjwt.security.JwtUtil;
import com.mycompany.proyectofemjwt.service.EmpleadoService;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.mycompany.proyectofemjwt.dao.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final EmpleadoService empleadoService;
    private final JwtUtil jwtUtil;

    public AuthController(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
        this.empleadoService = new EmpleadoService(
    new EmpleadoDAO(),
    new CargoDAO()
                
);
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> login(@RequestBody Map<String, String> credenciales) {
        String documento = credenciales.get("documento");
        String celular = credenciales.get("celular");

        if (documento == null || celular == null || documento.isBlank() || celular.isBlank()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "Debe ingresar documento y celular."));
        }

        List<Empleado> encontrados = empleadoService.buscarEmpleados(documento.trim(), false);
        
        System.out.println("Encontrados: " + encontrados.size());
        
        Empleado empleado = encontrados.stream()
                .filter(e -> e.getDocumento().trim().equals(documento.trim())
          && e.getCelular().trim().equals(celular.trim()))
                .findFirst()
                .orElse(null);

        if (empleado == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Credenciales incorrectas o empleado inactivo."));
        }

        String nombreCompleto = empleado.getNombres() + " " + empleado.getApellidos();
        String token = jwtUtil.generarToken(empleado.getDocumento(), nombreCompleto, empleado.getNombreCargo());

        return ResponseEntity.ok(Map.of(
                "token", token,
                "nombre", nombreCompleto,
                "cargo", empleado.getNombreCargo()
        ));
    }
}