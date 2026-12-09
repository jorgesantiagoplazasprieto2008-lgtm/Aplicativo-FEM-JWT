package com.mycompany.proyectofemjwt.DAO;

import com.mycompany.proyectofemjwt.Model.Afiliacion;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Contrato de acceso a datos para el Módulo 3.2 (Afiliación y Ahorro).
 */
public interface AfiliacionDAO {

    void guardar(Afiliacion afiliacion);

    Optional<Afiliacion> buscarPorId(int idAfiliacion);

    Optional<Afiliacion> buscarPorEmpleado(int idEmpleado);

    List<Afiliacion> listarTodas();

    void actualizarAporteMensual(int idAfiliacion, BigDecimal nuevoAporte);

    void sumarAporteASaldo(int idAfiliacion, BigDecimal montoAporte);
}
