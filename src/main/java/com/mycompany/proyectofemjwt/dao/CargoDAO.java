/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.proyectofemjwt.dao;

import java.util.List;
import com.mycompany.proyectofemjwt.Model.*;
import com.mycompany.proyectofemjwt.config.DatabaseConnection;
import com.mycompany.proyectofemjwt.exception.DataAcessException;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.Optional;
import org.springframework.stereotype.Repository;

/**
 *
 * @author Dilan
 */
@Repository
public class CargoDAO {
    
    private static final String SQLListar = "SELECT id_cargo, nombre, salario FROM cargo ORDER BY nombre ASC";
    private static final String SQLBuscarPorId = "SELECT id_cargo, nombre, salario FROM cargo WHERE id_cargo = ?";
    private static final String SQLinsertar = "INSERT INTO cargo (nombre, salario) VALUES (?, ?)";
    private static final String SQLActualizar = "UPDATE cargo SET nombre = ?, salario = ? WHERE id_cargo = ?";
    private static final String SQLExisteNombre = "SELECT COUNT(*) FROM cargo WHERE LOWER(nombre) = LOWER(?) AND (? IS NULL OR id_cargo <> ?)";

    public List<Cargo> listarTodos(){
        List<Cargo> cargos = new ArrayList<>();
        try(Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(SQLListar);
                ResultSet rs = ps.executeQuery()){
            while (rs.next()){
                cargos.add(mapearCargo(rs));
            }
            return cargos;
        }catch (SQLException ex){
            throw new DataAcessException("Error al listar los cargos.", ex);
        }
    }
    
    public Optional<Cargo> buscarPorId(int idCargo){
        try (Connection conn = DatabaseConnection.getConnection();
     PreparedStatement ps = conn.prepareStatement(SQLBuscarPorId)) {
            ps.setInt(1, idCargo);
            try (ResultSet rs = ps.executeQuery()){
                if(rs.next()){
                    return Optional.of(mapearCargo(rs));
                }
            }
            return Optional.empty();
        }catch(SQLException ex){
            throw new DataAcessException("Error al buscar el cargo por el id: " + ex);
        }
    }
    
    
    public Cargo insertar(Cargo cargo) {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQLinsertar, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, cargo.getNombre());
            ps.setBigDecimal(2, cargo.getSalario());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    cargo.setIdCargo(keys.getInt(1));
                }
            }
            return cargo;
        } catch (SQLException ex) {
            throw new DataAcessException("Error al registrar el cargo.", ex);
        }
    }
    
    public void actualizar (Cargo cargo){
        try(Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(SQLActualizar)){
            ps.setString(1, cargo.getNombre());
            ps.setBigDecimal(2, cargo.getSalario());
            ps.setInt(3, cargo.getIdCargo());
            ps.executeUpdate();
        }catch (SQLException ex){
            throw new DataAcessException("Error al actualizar el cargo.", ex);
        }
    }
    
    public boolean existeNombre(String nombre, Integer idExcluir){
            try(Connection conn = DatabaseConnection.getConnection();
                    PreparedStatement ps = conn.prepareStatement(SQLExisteNombre)){
                ps.setString(1, nombre);
                if(idExcluir == null){
                    ps.setNull(2, Types.INTEGER);
                    ps.setNull(3, Types.INTEGER);
                }else{
                    ps.setInt(2, idExcluir);
                    ps.setInt(3, idExcluir);
                }
                try(ResultSet rs = ps.executeQuery()){
                    return rs.next() && rs.getInt(1) > 0;
                }
            }catch (SQLException ex){
                throw new DataAcessException("Error al verificar si existe el cargo", ex);
        }
    }
    
    
    private Cargo mapearCargo (ResultSet rs) throws SQLException{
        Cargo cargo = new Cargo();
        cargo.setIdCargo(rs.getInt("id_cargo"));
        cargo.setNombre(rs.getString("nombre"));
        cargo.setSalario(rs.getBigDecimal("salario"));
        return cargo;
    }

}