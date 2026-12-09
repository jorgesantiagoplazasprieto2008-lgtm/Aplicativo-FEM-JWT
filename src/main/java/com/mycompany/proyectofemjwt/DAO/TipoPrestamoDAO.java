/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.proyectofemjwt.DAO;

import com.mycompany.proyectofemjwt.Model.TipoPrestamo;
import com.mycompany.proyectofemjwt.config.DatabaseConnection;
import com.mycompany.proyectofemjwt.exception.DataAcessException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

/**
 *
 * @author Usuario
 */
@Repository
public class TipoPrestamoDAO {

    private static final String SQL_LISTAR_TODOS = "SELECT id_tipo, nombre, monto_max, plazo_max, tasa " + "FROM tipo_prestamo ORDER BY id_tipo ASC";
    private static final String SQL_BUSCAR_POR_ID = "SELECT id_tipo, nombre, monto_max, plazo_max, tasa " + "FROM tipo_prestamo WHERE id_tipo = ?";
    private static final String SQL_INSERTAR = "INSERT INTO tipo_prestamo (nombre, monto_max, plazo_max, tasa) VALUES (?, ?, ?, ?)";
    private static final String SQL_ACTUALIZAR = "UPDATE tipo_prestamo SET nombre = ?, monto_max = ?, plazo_max = ?, tasa = ? WHERE id_tipo = ?";
    private static final String SQL_EXISTE_NOMBRE = "SELECT COUNT(*) FROM tipo_prestamo WHERE LOWER(nombre) = LOWER(?) AND (? IS NULL OR id_tipo<>?)";

    private TipoPrestamo mapearTipo(ResultSet rs) throws SQLException {
        TipoPrestamo t = new TipoPrestamo();
        t.setIdTipo(rs.getInt("id_tipo"));
        t.setNombre(rs.getString("nombre"));
        t.setMontoMax(rs.getBigDecimal("monto_max"));
        t.setPlazoMax(rs.getInt("plazo_max"));
        t.setTasa(rs.getBigDecimal("tasa"));
        return t;
    }

    public List<TipoPrestamo> listarTodos() {
        List<TipoPrestamo> tipos = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(SQL_LISTAR_TODOS); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                tipos.add(mapearTipo(rs));
            }
            return tipos;
        } catch (SQLException ex) {
            throw new DataAcessException("Error al consultar el tipo de préstamo por ID.", ex);
        }
    }

    public Optional<TipoPrestamo> buscarPorId(int idTipo) {
        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(SQL_BUSCAR_POR_ID)) {
            ps.setInt(1, idTipo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapearTipo(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException ex) {
            throw new DataAcessException("Eror al consultar el tipo de préstamo por ID.", ex);
        }
    }

    public TipoPrestamo insertar(TipoPrestamo tipo) {
        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(SQL_INSERTAR, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, tipo.getNombre());
            ps.setBigDecimal(2, tipo.getMontoMax());
            ps.setInt(3, tipo.getPlazoMax());
            ps.setBigDecimal(4, tipo.getTasa());
            ps.executeUpdate();
            
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    tipo.setIdTipo(keys.getInt(1));
                }
            }
            return tipo;
        } catch (SQLException ex) {
throw new DataAcessException("Error al registrar el tipo de préstamo.", ex);
        }
    }
    
    public void actualizar(TipoPrestamo tipo) {
        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(SQL_ACTUALIZAR)) {
            ps.setString(1, tipo.getNombre());
             ps.setBigDecimal(2, tipo.getMontoMax());
            ps.setInt(3, tipo.getPlazoMax());
            ps.setBigDecimal(4, tipo.getTasa());
            ps.setInt(5, tipo.getIdTipo());
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new DataAcessException("No se encontró el tipo de préstamo con ID: " + tipo.getIdTipo());
            }            
        } catch( SQLException ex) {
            throw new DataAcessException("Error al actualizar los paráetros del tipo préstamo.", ex);
        }
    }
    
    public boolean existeNombre(String nombre, Integer idExcluir) {
        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(SQL_EXISTE_NOMBRE)) {
              ps.setString(1, nombre);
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
            throw new DataAcessException("Error al verificar el numero del tipo de préstamo.", ex);
        }
    }
    
}
