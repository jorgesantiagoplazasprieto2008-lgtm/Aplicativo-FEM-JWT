/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.proyectofemjwt.dao;

import java.util.List;
import com.mycompany.proyectofemjwt.Model.Prestamo;
import com.mycompany.proyectofemjwt.config.DatabaseConnection;
import com.mycompany.proyectofemjwt.exception.DataAcessException;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Optional;
import org.springframework.stereotype.Repository;

/**
 *
 * @author Dilan
 */
@Repository
public class PrestamoDAO {
    
    private static final String SQLSelectBase = "SELECT p.id_prestamo, p.id_empleado, p.id_tipo, p.monto, p.plazo_meses, "
            + "p.tasa, p.cuota_mensual, p.descuenta_nomina, p.estado, p.fecha_solicitud, "
            + "CONCAT(e.nombres, ' ', e.apellidos) AS nombre_empleado, "
            + "tp.nombre AS nombre_tipo "
            + "FROM prestamo p "
            + "INNER JOIN empleado e ON p.id_empleado = e.id_empleado "
            + "INNER JOIN tipo_prestamo tp ON p.id_tipo = tp.id_tipo ";
    
    private static final String SQLListarTodos = SQLSelectBase + "ORDER BY p.id_prestamo DESC";
    
    private static final String SQLBuscarPoId = SQLSelectBase + "WHERE p.id_prestamo = ?";
    
    private static final String SQLCambiarEstado = "UPDATE prestamo SET estado = ? WHERE id_prestamo = ?";
    
    public Optional<Prestamo> buscarPorId(int idPrestamo) {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQLBuscarPoId)) {
            ps.setInt(1, idPrestamo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapearPrestamo(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException ex) {
            throw new DataAcessException("Error al buscar el préstamo por ID.", ex);
        }
    }
    
    public List<Prestamo> listarTodos() {
        List<Prestamo> lista = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQLListarTodos);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapearPrestamo(rs));
            }
            return lista;
        } catch (SQLException ex) {
            throw new DataAcessException("Error al listar los préstamos.", ex);
        }
    }
    
    public void cambiarEstado(int idprestamo, String nuevoEstado){
        try(Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(SQLCambiarEstado)){
            ps.setString(1, nuevoEstado);
            ps.setInt(2, idprestamo);
            ps.executeUpdate();
        }catch(SQLException ex){
            throw new DataAcessException("Error al actualizar el estado del prestamo.", ex);
        }
    }
    
    private Prestamo mapearPrestamo(ResultSet rs) throws SQLException {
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
        p.setNombreTipoPrestamo(rs.getString("nombre_tipo"));
        return p;
    }
    
}
