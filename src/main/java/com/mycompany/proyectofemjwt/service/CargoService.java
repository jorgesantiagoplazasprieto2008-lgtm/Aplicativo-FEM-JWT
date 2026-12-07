/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.proyectofemjwt.service;

import com.mycompany.proyectofemjwt.dao.CargoDAO;
import java.util.List;
import com.mycompany.proyectofemjwt.Model.Cargo;
import com.mycompany.proyectofemjwt.exception.BusinessException;
import java.math.BigDecimal;
import org.springframework.stereotype.Service;

/**
 *
 * @author Dilan
 */
@Service
public class CargoService {
    
    private final CargoDAO cargoDAO;

    public CargoService() {
    this.cargoDAO = new CargoDAO();
}
    
    public List<Cargo> listarCargos(){
        return cargoDAO.listarTodos();
    }
    
    public Cargo buscarPorId(int idCargo){
        return cargoDAO.buscarPorId(idCargo)
                .orElseThrow(() -> new BusinessException("No se encontró el cargo con ID: " + idCargo));
    }
    
    public Cargo registrarCargo(Cargo cargo){
        validarCargo(cargo);
        if(cargoDAO.existeNombre(cargo.getNombre().trim(), null)){
            throw new BusinessException("Ya esxiste un cargo con el nombre: " + cargo.getNombre());
        }
        
        cargo.setNombre(cargo.getNombre().trim());
        return cargoDAO.insertar(cargo);
    }
    
    public void actualizarCargo(Cargo cargo){
        if (cargoDAO.existeNombre(cargo.getNombre().trim(), cargo.getIdCargo())){
            throw new BusinessException("ya existe otro cargo con el nombre: " + cargo.getNombre());
        }
        
        cargo.setNombre(cargo.getNombre().trim());
        cargoDAO.actualizar(cargo);
    }
    
    private void validarCargo(Cargo cargo){
        if(cargo == null){
            throw new BusinessException("Los datos no pueden estar vacios");
        }
        
        if(cargo.getNombre() == null || cargo.getNombre().trim().isEmpty()){
            throw new BusinessException("El nombre del cargo es oblgatorio");
        }
        if (cargo.getSalario() == null || cargo.getSalario().compareTo(BigDecimal.ZERO) <= 0){
            throw new BusinessException("El salario base del cargo debe ser mayor a cero");
        }
    }
}
