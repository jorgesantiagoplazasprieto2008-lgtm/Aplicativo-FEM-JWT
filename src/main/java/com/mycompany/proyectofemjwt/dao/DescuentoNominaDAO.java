/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.proyectofemjwt.dao;

import com.mycompany.proyectofemjwt.Model.DescuentoNomina;
import com.mycompany.proyectofemjwt.config.DatabaseConnection;
import com.mycompany.proyectofemjwt.exception.DataAcessException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Repository;

/**
 *
 * @author Dilan
 */
@Repository
public class DescuentoNominaDAO {
    
    private static final String SQLinsertar = "INSERT INTO descuento_nomina(id_empleado, id_prestamo, periodo, concepto, valor) "
            + "VALUES (?, ?, ?, ?, ?)";
    
    private static final String SQLExistePeriodo = "SELECT COUNT(*) FROM descuento_nomina WHERE periodo = ?";
    
    private static final String SQLListarPorPeriodo = "SELECT d.id_descuento, d.id_empleado, d.id_prestamo, d.periodo, d.concepto, d.valor, "
            + "CONCAT(e.nombres, ' ', e.apellidos) AS nombre_empleado "
            + "FROM descuento_nomina d "
            + "INNER JOIN empleado e ON d.id_empleado = e.id_empleado "
            + "WHERE d.periodo = ? "
            + "ORDER BY e.apellidos ASC, e.nombres ASC, d.id_descuento ASC";
    
    private static final String SQLReposrtePrestamoTipoEstado = "SELECT tp.nombre AS tipo, p.estado, COUNT(*) AS cantidad, COALESCE(SUM(p.monto), 0) AS total_monto "
            + "FROM prestamo p "
            + "INNER JOIN tipo_prestamo tp ON p.id_tipo = tp.id_tipo "
            + "GROUP BY tp.nombre, p.estado "
            + "ORDER BY tp.nombre ASC, p.estado ASC";
    
    public DescuentoNomina insertar (DescuentoNomina d){
        try(Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(SQLinsertar, Statement.RETURN_GENERATED_KEYS)){
            ps.setInt(1, d.getIdEmpleado());
            if(d.getIdPrestamo() == null){
                ps.setNull(2, Types.INTEGER);
            }else{
                ps.setInt(2, d.getIdPrestamo());
            }
            ps.setString(3, d.getPeriodo());
            ps.setString(4, d.getConcepto());
            ps.setBigDecimal(5, d.getValor());
            ps.executeUpdate();
            
            try(ResultSet keys = ps.getGeneratedKeys()){
                if (keys.next()){
                    d.setIdDescuento(keys.getInt(1));
                }
            }
            return d;
        }catch (SQLException ex){
            throw new DataAcessException("Error al registrar el descuento de la nomina.", ex);
        }
    }
    
    public boolean existePeriodo(String periodo){
        try(Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(SQLExistePeriodo)){
            ps.setString(1, periodo);
            try(ResultSet rs = ps.executeQuery()){
                return rs.next() && rs.getInt(1) > 0;
            }
        }catch (SQLException ex){
            throw new DataAcessException("Error al verificar el periodo de la nomina.", ex);
        }
    }
    
    public List<DescuentoNomina> listarPorPeriodo (String periodo){
        List<DescuentoNomina> lista = new ArrayList<>();
        try(Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(SQLListarPorPeriodo)){
            ps.setString(1, periodo);
            try(ResultSet rs = ps.executeQuery()){
                while(rs.next()){
                    DescuentoNomina d = new DescuentoNomina();
                    d.setIdDescuento(rs.getInt("id_descuento"));
                    d.setIdEmpleado(rs.getInt("id_empleado"));
                    int idpres = rs.getInt("id_prestamo");
                    d.setIdPrestamo(rs.wasNull() ? null : idpres);
                    d.setPeriodo(rs.getString("periodo"));
                    d.setConcepto(rs.getString("concepto"));
                    d.setValor(rs.getBigDecimal("valor"));
                    d.setNombreEmpleado(rs.getString("nombre_empleado"));
                    lista.add(d);
                }
            }
            return lista;
        }catch (SQLException ex){
            throw new DataAcessException("Error al listar los documentos del periodo");
        }
    }
    
    public List<Map<String, Object>> reposrtePrestamoPorTipoYEstado(){
        List<Map<String, Object>> reporte = new ArrayList<>();
        try(Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(SQLReposrtePrestamoTipoEstado);
                ResultSet rs = ps.executeQuery()){
            while(rs.next()){
                Map<String, Object> fila = new LinkedHashMap<>();
                fila.put("tipo", rs.getString("tipo"));
                fila.put("estado", rs.getString("estado"));
                fila.put("cantidad", rs.getInt("cantidad"));
                fila.put("totalMonto", rs.getBigDecimal("total_monto"));
                reporte.add(fila);
            }
            return reporte;
        }catch (SQLException ex){
            throw new DataAcessException("Error al generar el reporte de prestamos.", ex);
        }
    }
    
}
