package com.mycompany.proyectofemjwt.service;

import com.mycompany.proyectofemjwt.DAO.AfiliacionDAO;
import com.mycompany.proyectofemjwt.Model.Afiliacion;
import com.mycompany.proyectofemjwt.Model.DescuentoNomina;
import com.mycompany.proyectofemjwt.Model.Empleado;
import com.mycompany.proyectofemjwt.Model.EstadoCuenta;
import com.mycompany.proyectofemjwt.Model.Prestamo;
import com.mycompany.proyectofemjwt.config.AppConfig;
import com.mycompany.proyectofemjwt.dao.DescuentoNominaDAO;
import com.mycompany.proyectofemjwt.dao.EmpleadoDAO;
import com.mycompany.proyectofemjwt.dao.PrestamoDAO;
import com.mycompany.proyectofemjwt.exception.BusinessException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;
import org.springframework.stereotype.Service;

/**
 * Capa de servicio para el Módulo 3.2 (Afiliación y Ahorro),
 * integrada con EmpleadoDAO (Módulo 3.1), PrestamoDAO (Módulo 3.3) y DescuentoNominaDAO (Módulo 3.6).
 */
@Service
public class AfiliacionServiceImpl implements AfiliacionService {

    private static final Pattern PATRON_PERIODO = Pattern.compile("^\\d{4}-(0[1-9]|1[0-2])$");

    private final AfiliacionDAO afiliacionDAO;
    private final EmpleadoDAO empleadoDAO;
    private final PrestamoDAO prestamoDAO;
    private final DescuentoNominaDAO descuentoNominaDAO;

    public AfiliacionServiceImpl(AfiliacionDAO afiliacionDAO,
                                 EmpleadoDAO empleadoDAO,
                                 PrestamoDAO prestamoDAO,
                                 DescuentoNominaDAO descuentoNominaDAO) {
        this.afiliacionDAO = afiliacionDAO;
        this.empleadoDAO = empleadoDAO;
        this.prestamoDAO = prestamoDAO;
        this.descuentoNominaDAO = descuentoNominaDAO;
    }

    private Empleado obtenerEmpleadoActivoValido(int idEmpleado) {
        if (idEmpleado <= 0) {
            throw new BusinessException("El identificador del empleado no es válido.");
        }
        Empleado empleado = empleadoDAO.buscarPorId(idEmpleado)
                .orElseThrow(() -> new BusinessException("No existe un empleado registrado con ID: " + idEmpleado));

        if (!empleado.isActivo()) {
            throw new BusinessException("El empleado se encuentra inactivo. Solo se permiten operaciones para empleados activos.");
        }
        return empleado;
    }

    private Afiliacion obtenerAfiliacionValida(int idEmpleado) {
        return afiliacionDAO.buscarPorEmpleado(idEmpleado)
                .orElseThrow(() -> new BusinessException("El empleado no se encuentra afiliado al fondo."));
    }

    private void validarPeriodo(String periodo) {
        if (periodo == null || !PATRON_PERIODO.matcher(periodo.trim()).matches()) {
            throw new BusinessException("El período debe tener el formato YYYY-MM (por ejemplo: 2026-12).");
        }
    }

    private void validarCapacidadEndeudamiento(Empleado empleado, BigDecimal aporteMensual) {
        BigDecimal totalCuotasVigentes = prestamoDAO.listarVigentesPorEmpleado(empleado.getIdEmpleado()).stream()
                .map(Prestamo::getCuotaMensual)
                .filter(c -> c != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal porcentajeMax = BigDecimal.valueOf(AppConfig.getInstance().getEndeudamientoMaxPorcentaje());
        BigDecimal limite = empleado.getSalario().multiply(porcentajeMax);
        BigDecimal compromisoTotal = aporteMensual.add(totalCuotasVigentes);

        if (compromisoTotal.compareTo(limite) > 0) {
            throw new BusinessException(
                    "El aporte mensual más las cuotas de préstamos vigentes supera el límite de endeudamiento permitido ("
                    + porcentajeMax.multiply(BigDecimal.valueOf(100)).stripTrailingZeros().toPlainString()
                    + "% del salario).");
        }
    }

    @Override
    public Afiliacion afiliarEmpleado(int idEmpleado, BigDecimal aporteMensual, LocalDate fechaAfiliacion)
            throws BusinessException {

        if (aporteMensual == null || aporteMensual.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("El aporte mensual debe ser mayor a cero.");
        }

        LocalDate fecha = (fechaAfiliacion != null) ? fechaAfiliacion : LocalDate.now();
        if (fecha.isAfter(LocalDate.now())) {
            throw new BusinessException("La fecha de afiliación no puede ser posterior a la fecha actual.");
        }

        Empleado empleado = obtenerEmpleadoActivoValido(idEmpleado);

        if (afiliacionDAO.buscarPorEmpleado(idEmpleado).isPresent()) {
            throw new BusinessException("El empleado ya se encuentra afiliado al Fondo de Empleados FEM.");
        }

        validarCapacidadEndeudamiento(empleado, aporteMensual);

        Afiliacion nueva = new Afiliacion();
        nueva.setIdEmpleado(idEmpleado);
        nueva.setFechaAfiliacion(fecha);
        nueva.setAporteMensual(aporteMensual);
        nueva.setSaldoAhorro(BigDecimal.ZERO);

        afiliacionDAO.guardar(nueva);
        return nueva;
    }

    @Override
    public Afiliacion registrarAporteMensual(int idEmpleado, String periodo) throws BusinessException {
        Afiliacion afiliacion = obtenerAfiliacionValida(idEmpleado);
        return registrarAporteMensual(idEmpleado, periodo, afiliacion.getAporteMensual());
    }

    @Override
    public Afiliacion registrarAporteMensual(int idEmpleado, String periodo, BigDecimal montoAporte)
            throws BusinessException {

        validarPeriodo(periodo);

        if (montoAporte == null || montoAporte.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("El valor del aporte mensual debe ser mayor a cero.");
        }

        obtenerEmpleadoActivoValido(idEmpleado);
        Afiliacion afiliacion = obtenerAfiliacionValida(idEmpleado);

        afiliacionDAO.sumarAporteASaldo(afiliacion.getIdAfiliacion(), montoAporte);

        String periodoLimpio = periodo.trim();
        DescuentoNomina movimiento = new DescuentoNomina();
        movimiento.setIdEmpleado(idEmpleado);
        movimiento.setIdPrestamo(null);
        movimiento.setPeriodo(periodoLimpio);
        movimiento.setConcepto("Aporte mensual fondo de empleados (" + periodoLimpio + ")");
        movimiento.setValor(montoAporte);
        descuentoNominaDAO.insertar(movimiento);

        return afiliacionDAO.buscarPorId(afiliacion.getIdAfiliacion()).orElse(afiliacion);
    }

    @Override
    public void actualizarAporteMensual(int idEmpleado, BigDecimal nuevoAporte) throws BusinessException {
        if (nuevoAporte == null || nuevoAporte.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("El nuevo aporte mensual debe ser mayor a cero.");
        }

        Empleado empleado = obtenerEmpleadoActivoValido(idEmpleado);
        Afiliacion afiliacion = obtenerAfiliacionValida(idEmpleado);

        validarCapacidadEndeudamiento(empleado, nuevoAporte);
        afiliacionDAO.actualizarAporteMensual(afiliacion.getIdAfiliacion(), nuevoAporte);
    }

    @Override
    public EstadoCuenta consultarEstadoCuenta(int idEmpleado) throws BusinessException {
        Afiliacion afiliacion = obtenerAfiliacionValida(idEmpleado);

        List<Prestamo> prestamosVigentes = prestamoDAO.listarVigentesPorEmpleado(idEmpleado);

        BigDecimal totalCuotas = prestamosVigentes.stream()
                .map(Prestamo::getCuotaMensual)
                .filter(c -> c != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal compromisoTotal = afiliacion.getAporteMensual().add(totalCuotas);

        return new EstadoCuenta(afiliacion, prestamosVigentes, totalCuotas, compromisoTotal);
    }

    @Override
    public Optional<Afiliacion> buscarPorEmpleado(int idEmpleado) {
        return afiliacionDAO.buscarPorEmpleado(idEmpleado);
    }

    @Override
    public List<Afiliacion> listarTodas() {
        return afiliacionDAO.listarTodas();
    }
}
