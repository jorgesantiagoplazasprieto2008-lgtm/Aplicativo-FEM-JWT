/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.proyectofemjwt.DAO;

import com.mycompany.proyectofemjwt.Model.PlanPago;
import com.mycompany.proyectofemjwt.config.DatabaseConnection;
import com.mycompany.proyectofemjwt.exception.DataAcessException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Repository;

/**
 *
 * @author Usuario
 */
@Repository
public class PlanPagoDAO {

    private static final String SQL_INSERTAR = "INSERT INTO plan_pago (id_prestamo, numero_cuota, valor_cuota, interes, abono_capital, saldo_restante) VALUES (?, ?, ?, ?, ?, ?)";
    private static final String SQL_LIST_POR_PRESTAMO = "SELECT id_plan, id_prestamo, numero_cuota, valor_cuota,interes, abono_capital, saldo_restante " + "FROM plan_pago where id_prestamo = ? ORDER BY numero_cuota ASC";

    public void insertarLote(int idPrestamo, List<PlanPago> cuotas) {
        if (cuotas == null || cuotas.isEmpty()) {
            return;
        }

        try (Connection conn = DatabaseConnection.getConnection()) {
            boolean autoCommitOriginal = conn.getAutoCommit();
            conn.setAutoCommit(false);

            try (PreparedStatement ps = conn.prepareStatement(SQL_INSERTAR)) {
                for (PlanPago cuota : cuotas) {
                    ps.setInt(1, idPrestamo);
                    ps.setInt(2, cuota.getNumeroCuota());
                    ps.setBigDecimal(3, cuota.getValorCuota());
                    ps.setBigDecimal(4, cuota.getInteres());
                    ps.setBigDecimal(5, cuota.getAbonoCapital());
                    ps.setBigDecimal(6, cuota.getSaldoRestante());
                    ps.addBatch();
                }
                ps.executeBatch();
                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(autoCommitOriginal);
            }
        } catch (SQLException ex) {
            throw new DataAcessException("Error al guardar el plan de pagos del préstamo. ", ex);
        }
    }

    public List<PlanPago> listarPorPrestamo(int idPrestamo) {
        List<PlanPago> plan = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(SQL_LIST_POR_PRESTAMO)) {
            ps.setInt(1, idPrestamo);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    PlanPago fila = new PlanPago();
                    fila.setIdPlan(rs.getInt("id_plan"));
                    fila.setIdPrestamo(rs.getInt("id_prestamo"));
                    fila.setNumeroCuota(rs.getInt("numero_cuota"));
                    fila.setValorCuota(rs.getBigDecimal("valor_cuota"));
                    fila.setInteres(rs.getBigDecimal("interes"));
                    fila.setAbonoCapital(rs.getBigDecimal("abono_capital"));
                    fila.setSaldoRestante(rs.getBigDecimal("saldo_restante"));
                    plan.add(fila);
                }
            }
            return plan;
        } catch (SQLException ex) {
            throw new DataAcessException("Error al consultar el plan de pagos del préstamo.", ex);
        }
    }
}
