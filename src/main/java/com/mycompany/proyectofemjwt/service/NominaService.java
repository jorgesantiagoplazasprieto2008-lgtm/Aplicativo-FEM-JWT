/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.proyectofemjwt.service;

import com.mycompany.proyectofemjwt.dao.DescuentoNominaDAO;
import com.mycompany.proyectofemjwt.dao.PrestamoDAO;
import com.mycompany.proyectofemjwt.exception.BusinessException;
import com.mycompany.proyectofemjwt.Model.*;
import com.mycompany.proyectofemjwt.config.DatabaseConnection;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.crypto.Mac;
import org.springframework.stereotype.Service;

/**
 *
 * @author Dilan
 */
@Service
public class NominaService {

    private final DescuentoNominaDAO descuentoDAO;
    private final PrestamoDAO prestamoDAO;

    public NominaService(DescuentoNominaDAO descuentoDAO, PrestamoDAO prestamoDAO) {
        this.descuentoDAO = descuentoDAO;
        this.prestamoDAO = prestamoDAO;
    }

    public Map<String, Object> generarDescuentosPeriodo(String periodo) {
        if (periodo == null || periodo.trim().isEmpty()) {
            throw new BusinessException("Debe ingresar el periodo (ej: 2026-12).");
        }

        String periodoLimpio = periodo.trim();

        if (descuentoDAO.existePeriodo(periodoLimpio)) {
            throw new BusinessException("Ya se generaron los descuento para el periodo " + periodoLimpio + ".");
        }

        int cantidadAportes = generarAportesAfiliados(periodoLimpio);
        int cantidadCuotas = generarCuotasPrestamosAprobados(periodoLimpio);

        if (cantidadAportes == 0 && cantidadCuotas == 0) {
            throw new BusinessException("No hay afiliados activos ni prestamos aprobados para descontar en este periodo");
        }

        return Map.of("mensaje", "Descuentos generados para " + periodoLimpio + " (" + cantidadAportes + " aportes, " + cantidadCuotas + " cuotas).",
                "aportes", cantidadAportes,
                "cuotas", cantidadCuotas
        );
    }

    public Map<String, Object> obtenerReportePeriodo(String periodo) {
        if (periodo == null || periodo.trim().isEmpty()) {
            throw new BusinessException("Debe indicar el perido a consultar");
        }

        List<DescuentoNomina> descuentos = descuentoDAO.listarPorPeriodo(periodo.trim());
        BigDecimal totalRecaudado = descuentos.stream().map(DescuentoNomina::getValor).reduce(BigDecimal.ZERO, BigDecimal::add);

        Map<String, Object> resultado = new LinkedHashMap<>();
        resultado.put("periodo", periodo.trim());
        resultado.put("descuentos", descuentos);
        resultado.put("totalRecaudado", totalRecaudado);
        return resultado;
    }

    public List<Map<String, Object>> obtenerReportePrestamo() {
        return descuentoDAO.reposrtePrestamoPorTipoYEstado();
    }

    public int generarAportesAfiliados(String periodo) {
        String sql = "SELECT a.id_empleado, a.aporte_mensual "
                + "FROM afiliacion a "
                + "INNER JOIN empleado e ON a.id_empleado = e.id_empleado "
                + "WHERE e.activo = TRUE AND a.aporte_mensual > 0";

        int contador = 0;

        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                DescuentoNomina d = new DescuentoNomina();
                d.setIdEmpleado(rs.getInt("id_empleado"));
                d.setIdPrestamo(null);
                d.setPeriodo(periodo);
                d.setConcepto("Aporte mensual al fondo");
                d.setValor(rs.getBigDecimal("aporte_mensual"));
                descuentoDAO.insertar(d);
                contador++;
            }
        } catch (SQLException ex) {
            throw new BusinessException("Error al consultar los aportes del afiliado: " + ex.getMessage());
        }
        return contador;
    }

    public int generarCuotasPrestamosAprobados(String periodo) {
        List<Prestamo> prestamos = prestamoDAO.listarTodos();

        int contador = 0;
        for (Prestamo p : prestamos) {
            boolean esAprobado = "aprobado".equalsIgnoreCase(p.getEstado()) || "en_pago".equalsIgnoreCase(p.getEstado());
            if (esAprobado && p.isDescuentaNomina()) {
                DescuentoNomina d = new DescuentoNomina();
                d.setIdEmpleado(p.getIdEmpleado());
                d.setIdPrestamo(p.getIdPrestamo());
                d.setPeriodo(periodo);
                d.setConcepto("Cuota prestamo #" + p.getIdPrestamo());
                System.out.println("DEBUG Préstamo #" + p.getIdPrestamo() + " cuota=" + p.getCuotaMensual());
                d.setValor(p.getCuotaMensual());
                descuentoDAO.insertar(d);
                contador++;
            }
        }
        return contador;
    }

}
