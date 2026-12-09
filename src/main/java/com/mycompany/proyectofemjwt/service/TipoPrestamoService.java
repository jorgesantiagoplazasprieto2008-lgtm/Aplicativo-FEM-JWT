/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.proyectofemjwt.service;

import com.mycompany.proyectofemjwt.DAO.TipoPrestamoDAO;
import com.mycompany.proyectofemjwt.Model.TipoPrestamo;
import com.mycompany.proyectofemjwt.exception.BusinessException;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 *
 * @author Usuario
 */
@Service
public class TipoPrestamoService {

    private final TipoPrestamoDAO tipoPrestamoDAO;

    public TipoPrestamoService(TipoPrestamoDAO tipoPrestamoDAO) {
        this.tipoPrestamoDAO = tipoPrestamoDAO;
    }

    public List<TipoPrestamo> listarTodos() {
        return tipoPrestamoDAO.listarTodos();
    }

    public TipoPrestamo buscarPorId(int idTipo) {
        return tipoPrestamoDAO.buscarPorId(idTipo).orElseThrow(() -> new BusinessException("No se encontró el tipo de préstamo con ID: " + idTipo));
    }

    public TipoPrestamo registrar(TipoPrestamo tipo) {
        validarParametros(tipo);
        String nombreLimpio = tipo.getNombre().trim();
        if (tipoPrestamoDAO.existeNombre(nombreLimpio, null)) {
            throw new BusinessException("Ya existe un tipo de préstamo llamado: " + nombreLimpio);
        }
        tipo.setNombre(nombreLimpio);
        return tipoPrestamoDAO.insertar(tipo);
    }

    public TipoPrestamo actualizarParametros(int idTipo, String nombre, BigDecimal montoMax, Integer plazoMax, BigDecimal tasa) {
        TipoPrestamo existente = buscarPorId(idTipo);
        String nombreFinal = (nombre != null && !nombre.trim().isEmpty()) ? nombre.trim() : existente.getNombre();

        existente.setNombre(nombreFinal);
        existente.setMontoMax(montoMax);
        existente.setPlazoMax(plazoMax);
        existente.setTasa(tasa);
        validarParametros(existente);

        if (tipoPrestamoDAO.existeNombre(nombreFinal, idTipo)) {
            throw new BusinessException("Ya existe otro tipo de préstamo llamado: " + nombreFinal);
        }

        tipoPrestamoDAO.actualizar(existente);
        return existente;
    }

    private void validarParametros(TipoPrestamo tipo) {
        if (tipo == null) {
            throw new BusinessException("Los datos del tipo de préstamo no pueden estar vacíos.");
        }
        if (tipo.getNombre() == null || tipo.getNombre().trim().isEmpty()) {
            throw new BusinessException("El nombre del tipo de préstamo es obligatorio.");
        }
        if (tipo.getMontoMax() == null || tipo.getMontoMax().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("El monto máximo debe ser mayor a cero.");
        }
        if (tipo.getPlazoMax() == null || tipo.getPlazoMax() <= 0) {
            throw new BusinessException("El plazo máximo en meses debe ser mayor a cero.");
        }
        if (tipo.getTasa() == null || tipo.getTasa().compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException("La tasa mensual no puede ser negativa.");
        }
    }
}

