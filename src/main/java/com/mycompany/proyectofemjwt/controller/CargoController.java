package com.mycompany.proyectofemjwt.controller;

import com.mycompany.proyectofemjwt.Model.Cargo;
import com.mycompany.proyectofemjwt.service.CargoService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.mycompany.proyectofemjwt.dao.CargoDAO;

@RestController
@RequestMapping("/api/cargos")
public class CargoController {

    private final CargoService cargoService;

    public CargoController() {
        this.cargoService = new CargoService();
    }

    @GetMapping
    public List<Cargo> listar() {
        return cargoService.listarCargos();
    }
}