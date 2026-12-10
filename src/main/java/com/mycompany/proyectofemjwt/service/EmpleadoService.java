/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.proyectofemjwt.service;

import com.mycompany.proyectofemjwt.Model.*;
import com.mycompany.proyectofemjwt.dao.*;
import com.mycompany.proyectofemjwt.exception.BusinessException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;

/**
 *
 * @author Dilan
 */
@Service
public class EmpleadoService {

    private final EmpleadoDAO empleadoDAO;
    private final CargoDAO cargoDAO;

    public EmpleadoService(EmpleadoDAO empleadoDAO, CargoDAO cargoDAO) {
        this.empleadoDAO = empleadoDAO;
        this.cargoDAO = cargoDAO;
    }

    //Registro de emplaedo validadndo datos obligatorios
    public Empleado registrarEmpleado(Empleado empleado) {
        validarDatosObligatorios(empleado);
        validarCargoYSalario(empleado);

        if (empleadoDAO.existeDocumento(empleado.getDocumento(), null)) {
            throw new BusinessException("Ya existe un empleadoo con el documento: " + empleado.getDocumento());
        }
        if (empleadoDAO.existeCelular(empleado.getCelular(), null)) {
            throw new BusinessException("Ya existe un empleado con el numero de celuar: " + empleado.getCelular());
        }

        empleado.setActivo(true);
        return empleadoDAO.insertar(empleado);
    }

    //Editar los datos de un empleado
    public void validarActualizacion(Empleado empleado) {
        if (empleado == null || empleado.getIdEmpleado() == null || empleado.getIdEmpleado() <= 0) {
            throw new BusinessException("El ID del empleado no es valido.");
        }
        validarDatosObligatorios(empleado);
        validarCargoYSalario(empleado);
        if (empleadoDAO.existeDocumento(empleado.getDocumento(), empleado.getIdEmpleado())) {
            throw new BusinessException("El documento " + empleado.getDocumento() + " ya pertenece a otro empleado.");
        }
        if (empleadoDAO.existeCelular(empleado.getCelular(), empleado.getIdEmpleado())) {
            throw new BusinessException("El numero " + empleado.getCelular() + " ya esta vinculado a otro empleado");
        }
    }

    public void actualizarEmpleado(Empleado empleado) {
        validarActualizacion(empleado);
        empleadoDAO.actualizar(empleado);
    }

    public List<Empleado> listarEmpleados(boolean incluirInactivos) {
        return empleadoDAO.listarTodos(incluirInactivos);
    }

    //Listar empleados
    public List<Empleado> buscarEmpleados(String criterio, boolean incluirInactivos) {
        if (criterio == null || criterio.trim().isEmpty()) {
            return listarEmpleados(incluirInactivos);
        }
        return empleadoDAO.buscarPorDocumentoOApellido(criterio.trim(), incluirInactivos);
    }

    //Inactivar empleado (Borrado logico)
    public void inactivarEmpleado(int idEmpleado) {
        Optional<Empleado> existe = empleadoDAO.buscarPorId(idEmpleado);
        if (existe.isEmpty()) {
            throw new BusinessException("No se encontro el empleado con ID: " + idEmpleado);
        }
        if (!existe.get().isActivo()) {
            throw new BusinessException("El empleado ya se encuentra inactivo");
        }
        empleadoDAO.cambiarEstado(idEmpleado, false);
    }
                
    //Listar los cargos disoponibles para su asignacion
    public List<Cargo> listarCargos() {
        return cargoDAO.listarTodos();
    }

    //Metodo prar validacion de los datos
    private void validarDatosObligatorios(Empleado empleado) {
        if (empleado == null) {
            throw new BusinessException("Los datos no pueden estar vacios");
        }

        if (esVacio(empleado.getDocumento())) {
            throw new BusinessException("El documento es obligatorio");
        }

        if (esVacio(empleado.getNombres())) {
            throw new BusinessException("Nombres son obligatorios");
        }
        if (esVacio(empleado.getApellidos())) {
            throw new BusinessException("Los Apellidos son obligatorios");
        }

        if (esVacio(empleado.getCelular())) {
            throw new BusinessException("El celular es obligatorio");
        }

        if (empleado.getFechaNacimiento() == null || empleado.getFechaNacimiento().isAfter(LocalDate.now())) {
            throw new BusinessException("La fecha de nacimiento no puede esatr vacio y no puede ser mayo a la fecha actual");
        }
    }

    private void validarCargoYSalario(Empleado empleado) {
        if (empleado.getCargoId() <= 0 || cargoDAO.buscarPorId(empleado.getCargoId()).isEmpty()) {
            throw new BusinessException("Debe seleccionar un cargo valido");
        }

        if (empleado.getSalario() == null || empleado.getSalario().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("El salario debe ser mayor a cero");
        }
    }

    private boolean esVacio(String texto) {
        return texto == null || texto.trim().isEmpty();
    }
}
