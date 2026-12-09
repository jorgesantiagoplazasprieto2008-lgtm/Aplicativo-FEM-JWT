/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.proyectofemjwt.dao;
import com.mycompany.proyectofemjwt.config.DatabaseConnection;
import com.mycompany.proyectofemjwt.dao.CargoDAO;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.Statement;
import com.mycompany.proyectofemjwt.Model.Empleado;
import com.mycompany.proyectofemjwt.exception.DataAcessException;
import java.math.BigDecimal;
import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;
/**
 *
 * @author Dilan
 */
@Repository
public class EmpleadoDAO {
    
    private static final String SELECT_BASE = 
            "SELECT e.id_empleado, e.documento, e.nombres, e.apellidos, e.celular, "
            + "e.correo, e.direccion, e.fecha_nacimiento, e.cargo_id, e.salario, e.activo, "
            + "c.nombre AS nombre_cargo "
            + "FROM empleado e "
            + "INNER JOIN cargo c ON e.cargo_id = c.id_cargo ";
    
    private static final String SQLInsertar = 
            "INSERT INTO empleado (documento, nombres, apellidos, celular, correo, direccion, "
            + "fecha_nacimiento, cargo_id, salario, activo) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
    
    private static final String SQLActualizar = "UPDATE empleado SET documento = ?, nombres = ?, apellidos = ?, celular = ?, "
            + "correo = ?, direccion = ?, fecha_nacimiento = ?, cargo_id = ?, salario = ? "
            + "WHERE id_empleado = ?";
    
    private static final String SQLCambiarEstado = "UPDATE empleado SET activo = ? WHERE id_empleado = ?";
    
    private static final String SQLBuscarPorId = SELECT_BASE + "WHERE e.id_empleado = ?";
    
    private static final String SQLListarTodos = SELECT_BASE + "WHERE (? = TRUE OR e.activo = TRUE) ORDER BY e.apellidos ASC, e.nombres ASC";
    
    private static final String SQLBucarFiltro = SELECT_BASE + "WHERE (? = TRUE OR e.activo = TRUE) "
            + "AND (e.documento LIKE ? OR LOWER(e.apellidos) LIKE LOWER(?)) "
            + "ORDER BY e.apellidos ASC, e.nombres ASC";
    
    private static final String SQLExisteDocumento = "SELECT COUNT(*) FROM empleado WHERE documento = ? "
            + "AND (? IS NULL OR id_empleado <> ?)";
    
    private static final String SQLExisteCelular = "SELECT COUNT(*) FROM empleado WHERE celular = ? "
            + "AND (? IS NULL OR id_empleado <> ?)";
    
    
    public Empleado insertar (Empleado empleado){
        try(Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(SQLInsertar, Statement.RETURN_GENERATED_KEYS)){
            ps.setString(1, empleado.getDocumento());
            ps.setString(2, empleado.getNombres());
            ps.setString(3, empleado.getApellidos());
            ps.setString(4, empleado.getCelular());
            ps.setString(5, empleado.getCorreo());
            ps.setString(6, empleado.getDireccion());
            ps.setDate(7, Date.valueOf(empleado.getFechaNacimiento()));
            ps.setInt(8, empleado.getCargoId());
            ps.setBigDecimal(9, empleado.getSalario());
            ps.setBoolean(10, empleado.isActivo());
            ps.executeUpdate();
            
            try(ResultSet keys = ps.getGeneratedKeys()){
                if(keys.next()){
                    empleado.setIdEmpleado(keys.getInt(1));
                }
            }
            return empleado;
        }catch(SQLException ex){
            throw new DataAcessException("Error al registrar el empleado.", ex);
        }
    }
    
    public void actualizar(Empleado empleado) {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQLActualizar)) {
            ps.setString(1, empleado.getDocumento());
            ps.setString(2, empleado.getNombres());
            ps.setString(3, empleado.getApellidos());
            ps.setString(4, empleado.getCelular());
            ps.setString(5, empleado.getCorreo());
            ps.setString(6, empleado.getDireccion());
            ps.setDate(7, Date.valueOf(empleado.getFechaNacimiento()));
            ps.setInt(8, empleado.getCargoId());
            ps.setBigDecimal(9, empleado.getSalario());
            ps.setInt(10, empleado.getIdEmpleado());
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new DataAcessException("Error al actualizar el empleado.", ex);
        }
    }

    public void cambiarEstado(int idEmpleado, boolean activo) {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQLCambiarEstado)) {
            ps.setBoolean(1, activo);
            ps.setInt(2, idEmpleado);
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new DataAcessException("Error al cambiar el estado del empleado.", ex);
        }
    }
    
    public Optional<Empleado> buscarPorId(int idEmpleado){
        try(Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(SQLBuscarPorId)){
            ps.setInt(1, idEmpleado);
            try (ResultSet rs = ps.executeQuery()){
                if(rs.next()){
                    return Optional.of(mapearEmpleado(rs));
                }
                return Optional.empty();
            }
        }catch (SQLException ex){
            throw new DataAcessException("Error al buscar el empleado.", ex);
        }
    }
    
    public List<Empleado> listarTodos(boolean incluirInactivos) {
        List<Empleado> empleados = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQLListarTodos)) {
            ps.setBoolean(1, incluirInactivos);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    empleados.add(mapearEmpleado(rs));
                }
            }
            return empleados;
        } catch (SQLException ex) {
            throw new DataAcessException("Error al listar los empleados.", ex);
        }
    }
    
    public List<Empleado> buscarPorDocumentoOApellido(String criterio, boolean incluirInactivos){
        List<Empleado> empleados = new ArrayList<>();
        String patron = "%" + criterio + "%";
        try(Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(SQLBucarFiltro)){
            ps.setBoolean(1, incluirInactivos);
            ps.setString(2, patron);
            ps.setString(3, patron);
            try(ResultSet rs = ps.executeQuery()){
                while (rs.next()) {
                    empleados.add(mapearEmpleado(rs));
                }
            }
            return empleados;
        }catch (SQLException ex){
            throw new DataAcessException("Error al buscar empleados.", ex);
        }
    }
    
    public boolean existeDocumento (String documento, Integer idExcluir){
        return existeCampoUnico(SQLExisteDocumento, documento, idExcluir);
    }
    
    public boolean existeCelular (String celular, Integer idExcluier){
        return existeCampoUnico(SQLExisteCelular, celular, idExcluier);
    }
    
    private boolean existeCampoUnico(String sql, String valor, Integer idExcluir) {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, valor);
            if (idExcluir == null) {
                ps.setNull(2, Types.INTEGER);
                ps.setNull(3, Types.INTEGER);
            } else {
                ps.setInt(2, idExcluir);
                ps.setInt(3, idExcluir);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException ex) {
            throw new DataAcessException("Error al validar unicidad del empleado.", ex);
        }
    }
    
    private Empleado mapearEmpleado(ResultSet rs) throws SQLException {
        Empleado e = new Empleado();
        e.setIdEmpleado(rs.getInt("id_empleado"));
        e.setDocumento(rs.getString("documento"));
        e.setNombres(rs.getString("nombres"));
        e.setApellidos(rs.getString("apellidos"));
        e.setCelular(rs.getString("celular"));
        e.setCorreo(rs.getString("correo"));
        e.setDireccion(rs.getString("direccion"));
        Date fechaNac = rs.getDate("fecha_nacimiento");
        if (fechaNac != null) {
            e.setFechaNacimiento(fechaNac.toLocalDate());
        }
        e.setCargoId(rs.getInt("cargo_id"));
        e.setNombreCargo(rs.getString("nombre_cargo"));
        e.setSalario(rs.getBigDecimal("salario"));
        e.setActivo(rs.getBoolean("activo"));
        return e;
    }
}
