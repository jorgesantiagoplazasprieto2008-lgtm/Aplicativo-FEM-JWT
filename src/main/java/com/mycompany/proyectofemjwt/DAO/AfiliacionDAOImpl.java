/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.proyectofemjwt.DAO;

import com.mycompany.proyectofemjwt.Model.Afiliacion;
import com.mycompany.proyectofemjwt.Model.Prestamo;
import com.mycompany.proyectofemjwt.config.DatabaseConnection;
import com.mycompany.proyectofemjwt.exception.DataAcessException;
import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 *
 * @author Usuario
 */
public class AfiliacionDAOImpl implements AfiliacionDAO {

    //Metodo auxiliar de mapeo de datos que se van a desplegar
    private Afiliacion mapearAfiliacion(ResultSet rs) throws SQLException {
        Afiliacion A = new Afiliacion();
        A.setIdAfiliacion(rs.getInt("id_afiliacion"));
        A.setIdEmpleado(rs.getInt("id_empleado"));
        Date fecha = rs.getDate("fecha_afiliacion");
        if (fecha != null) {
            A.setFechaAfiliacion(fecha.toLocalDate());
        }

        A.setAporteMensual(rs.getBigDecimal("aporte_mensual"));
        A.setSaldoAhorro(rs.getBigDecimal("saldo_ahorro"));
        return A;
    }

    @Override
    public void guardar(Afiliacion afiliacion) {
        String cons = "INSERT INTO afiliacion (id_empleado, fecha_afiliacion, aporte_mensual, saldo_ahorro) " + "VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(cons, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, afiliacion.getIdEmpleado());
            ps.setDate(2, Date.valueOf(afiliacion.getFechaAfiliacion()));
            ps.setBigDecimal(3, afiliacion.getAporteMensual());
            ps.setBigDecimal(4, afiliacion.getSaldoAhorro() != null ? afiliacion.getSaldoAhorro() : BigDecimal.ZERO);

            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new DataAcessException("No se pudo registrar la afiliación del empleado. ");
            }
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    afiliacion.setIdAfiliacion(rs.getInt(1));
                }
            } catch (SQLException ex) {
                throw new DataAcessException("Error al guardar la afiliación en la base de datos.", ex);
            }
        } catch (SQLException ex) {
            throw new DataAcessException("Error al guardar la afiliación en la base de datos.", ex);
        }

    }

    @Override
    public Optional<Afiliacion> buscarPorId(int idAfiliacion) {
        String cons = "SELECT id_afiliacion, id_empleado, fecha_afiliacion, aporte_mensual, saldo_ahorro " + "FROM afiliacion WHERE id_afiliacion = ?";

        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(cons)) {
            ps.setInt(1, idAfiliacion);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapearAfiliacion(rs));
                }
                return Optional.empty();
            } catch (SQLException ex) {
                throw new DataAcessException("Error al consultar la afiliación por ID.", ex);
            }
        } catch (SQLException ex) {
            throw new DataAcessException("Error al consultar la afiliacion por ID.", ex);
        }
    }

    @Override
    public Optional<Afiliacion> buscarPorEmpleado(int idEmpleado) {
        String cons = "SELECT id_afiliacion, id_empleado, fecha_afiliacion, aporte_mensual, saldo_ahorro " + "FROM afiliacion WHERE id_empleado = ?";

        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(cons)) {
            ps.setInt(1, idEmpleado);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapearAfiliacion(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException ex) {
            throw new DataAcessException("Error al consultar la afiliación del empleado.", ex);
        }
    }

    @Override
    public List<Afiliacion> listarTodas() {
        String cons = "SELECT id_afiliacion, id_empleado, fecha_afiliacion, aporte_mensual, saldo_ahorro " + "FROM afiliacion ORDER BY id_afiliacion ASC";

        List<Afiliacion> lista = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(cons); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapearAfiliacion(rs));
            }
            return lista;
        } catch (SQLException ex) {
            throw new DataAcessException("Error al listar las afiliaciones del fondo.", ex);
        }
    }

    @Override
    public void actualizarAporteMensual(int idAfiliacion, BigDecimal nuevoAporte) {
        String cons = "UPDATE afiliacion SET aporte_mensual = ? WHERE id_afiliacion = ?";

        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(cons)) {
            ps.setBigDecimal(1, nuevoAporte);
            ps.setInt(2, idAfiliacion);
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new DataAcessException("No se encontró la afiliación con ID " + idAfiliacion + " para actualizar el aporte.");
            }
        } catch (SQLException ex) {
            throw new DataAcessException("Error al actualizar el aporte mensual.", ex);
        }
    }

    @Override
    public void sumarAporteASaldo(int idAfiliacion, BigDecimal montoAporte) {
        String cons = "UPDATE afiliacion SET saldo_ahorro = saldo_ahorro + ? WHERE id_afiliacion = ?";
        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(cons)) {
            ps.setBigDecimal(1, montoAporte);
            ps.setInt(2, idAfiliacion);
            int filas = ps.executeUpdate();

            if (filas == 0) {
                throw new DataAcessException("No se encontró la afiliación con ID " + idAfiliacion + " para actualizar el saldo.");
            }
        } catch (SQLException ex) {
            throw new DataAcessException("Error al incrementar el saldo de ahorro del afiliado.", ex);
        }
    }

    @Override
    @Deprecated(forRemoval = true)
    public boolean existeEmpleadoActivoProvisional(int idEmpleado) {
        String cons = "SELECT 1 FROM empleado WHERE id_empleado = ? AND activo = TRUE";

        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(cons)) {
            ps.setInt(1, idEmpleado);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException ex) {
            throw new DataAcessException("Error provisional al validar si el empleado está activo. ", ex);
        }
    }

    @Override
    @Deprecated(forRemoval = true)
    public void registrarmovimientoAporteProvisional(int idEmpleado, String periodo, String concepto, BigDecimal valor) {
        String cons = "INSERT INTO descuento_nomina (id_empleado, id_prestamo, periodo, concepto, valor) " + "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(cons)) {
            ps.setInt(1, idEmpleado);
            ps.setNull(2, Types.INTEGER);
            ps.setString(3, periodo);
            ps.setString(4, concepto);
            ps.setBigDecimal(5, valor);

            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new DataAcessException("Error provisional al registrar el aporte en descuento_nomina.", ex);
        }
    }

    @Override
    @Deprecated(forRemoval = true)
    public List<Prestamo> listadoPrestamosVigentesProvisional(int idEmpleado) {
       String cons = "SELECT p.id_prestamo, p.id_empleado, p.id_tipo, p.monto, p.plazo_meses, "
            + "p.tasa, p.cuota_mensual, p.descuenta_nomina, p.estado, p.fecha_solicitud, "
            + "CONCAT(e.nombres, ' ', e.apellidos) AS nombre_empleado, "
            + "tp.nombre AS tipo_prestamo_nombre "
            + "FROM prestamo p "
            + "INNER JOIN empleado e ON p.id_empleado = e.id_empleado "
            + "INNER JOIN tipo_prestamo tp ON p.id_tipo = tp.id_tipo "
            + "WHERE p.id_empleado = ? AND p.estado IN ('aprobado', 'en_pago') "
            + "ORDER BY p.fecha_solicitud DESC";
        List<Prestamo> vigente = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(cons)) {
            ps.setInt(1, idEmpleado);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Prestamo p = new Prestamo();
                    p.setIdPrestamo(rs.getInt("id_prestamo"));
                    p.setIdEmpleado(rs.getInt("id_empleado"));
                    p.setIdTipo(rs.getInt("id_tipo"));
                    p.setMonto(rs.getBigDecimal("monto"));
                    p.setPlazoMeses(rs.getInt("plazo_meses"));
                    p.setTasa(rs.getBigDecimal("tasa"));
                    p.setCuotaMensual(rs.getBigDecimal("cuota_mensual"));
                    p.setDescuentaNomina(rs.getBoolean("descuenta_nomina"));
                    p.setEstado(rs.getString("estado"));
                    Date fecha = rs.getDate("fecha_solicitud");
                    if (fecha != null) {
                        p.setFechaSolicitud(fecha.toLocalDate());
                    }
                    p.setNombreEmpleado(rs.getString("nombre_empleado"));
                    p.setTipoPrestamoNombre(rs.getString("tipo_prestamo_nombre"));
                    vigente.add(p);
                }
            }
            return vigente;
        } catch (SQLException ex) {
            throw new DataAcessException("Error provisional al consultar préstamos vigentes del afiliado.", ex);
        }
    }    
}

