/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.proyectofemjwt.dao;

import com.mycompany.proyectofemjwt.Model.*;
import com.mycompany.proyectofemjwt.config.DatabaseConnection;
import com.mycompany.proyectofemjwt.exception.DataAcessException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

/**
 *
 * @author Dilan
 */
@Repository
public class FirmaDAO {

    private static final String SQLInsertar
            = "INSERT INTO firma (doc_tipo, referencia_id, firmante, codigo_otp, enviado_el, estado) "
            + "VALUES (?, ?, ?, ?, ?, ?)";

    private static final String SQLBuscarPendiente
            = "SELECT id_firma, doc_tipo, referencia_id, firmante, codigo_otp, enviado_el, firmado_el, estado "
            + "FROM firma "
            + "WHERE doc_tipo = ? AND referencia_id = ? AND firmante = ? AND estado = 'pendiente' "
            + "ORDER BY id_firma DESC LIMIT 1";

    private static final String SQLMarcarFirmado
            = "UPDATE firma SET estado = 'firmado', firmado_el = ? WHERE id_firma = ?";

    private static final String SQLMarcarVencido
            = "UPDATE firma SET estado = 'vencido' WHERE id_firma = ?";

    private static final String SQLListarPorDocumento
            = "SELECT id_firma, doc_tipo, referencia_id, firmante, codigo_otp, enviado_el, firmado_el, estado "
            + "FROM firma "
            + "WHERE doc_tipo = ? AND referencia_id = ? "
            + "ORDER BY id_firma ASC";

    private static final String SQLTieneFirmaCompleta
            = "SELECT COUNT(DISTINCT firmante) FROM firma "
            + "WHERE doc_tipo = 'prestamo' AND referencia_id = ? AND estado = 'firmado' "
            + "AND firmante IN ('empleado', 'gerente')";

    public Firma insertar(Firma firma) {
        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(SQLInsertar, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, firma.getDocTipo());
            ps.setInt(2, firma.getReferenciaId());
            ps.setString(3, firma.getFirmante());
            ps.setString(4, firma.getCodigoOtp());
            ps.setTimestamp(5, Timestamp.valueOf(firma.getEnviadoEl()));
            ps.setString(6, firma.getEstado());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    firma.setIdFirma(keys.getInt(1));
                }
            }
            return firma;
        } catch (SQLException ex) {
            throw new DataAcessException("Error al registrar la solicitid de firma.", ex);
        }
    }

    public Optional<Firma> buscarPendiente(String docTipo, int referenciaId, String firmante) {
        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(SQLBuscarPendiente)) {
            ps.setString(1, docTipo);
            ps.setInt(2, referenciaId);
            ps.setString(3, firmante);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapearFirma(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException ex) {
            throw new DataAcessException("Error al buscar la firma pendiente.", ex);
        }
    }

    public void marcarFirmado(int idFirma, LocalDateTime firmadoEl) {
        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(SQLMarcarFirmado)) {
            ps.setTimestamp(1, Timestamp.valueOf(firmadoEl));
            ps.setInt(2, idFirma);
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new DataAcessException("Error al Registrar la firma.", ex);
        }
    }

    public void marcarVencido(int idFirma) {
        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(SQLMarcarVencido)) {
            ps.setInt(1, idFirma);
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new DataAcessException("Error al marcar la firma como vencida.", ex);
        }
    }

    public List<Firma> listarPorDocumento(String docTipo, int referenciaId) {
        List<Firma> firmas = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(SQLListarPorDocumento)) {
            ps.setString(1, docTipo);
            ps.setInt(2, referenciaId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    firmas.add(mapearFirma(rs));
                }
            }
            return firmas;
        } catch (SQLException ex) {
            throw new DataAcessException("Error al listar las firmas del documento.", ex);
        }
    }

    public boolean tieneDobleFirmaPrestamo(int idPrestamo) {
        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(SQLTieneFirmaCompleta)) {
            ps.setInt(1, idPrestamo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) == 2;
            }
        } catch (SQLException ex) {
            throw new DataAcessException("Error al verificar la doble firma del prestamo.", ex);
        }
    }

    private Firma mapearFirma(ResultSet rs) throws SQLException {
        Firma f = new Firma();
        f.setIdFirma(rs.getInt("id_firma"));
        f.setDocTipo(rs.getString("doc_tipo"));
        f.setReferenciaId(rs.getInt("referencia_id"));
        f.setFirmante(rs.getString("firmante"));
        f.setCodigoOtp(rs.getString("codigo_otp"));
        Timestamp enviado = rs.getTimestamp("enviado_el");
        if (enviado != null) {
            f.setEnviadoEl(enviado.toLocalDateTime());
        }
        Timestamp firmado = rs.getTimestamp("firmado_el");
        if (firmado != null) {
            f.setFirmadoEl(firmado.toLocalDateTime());
        }
        f.setEstado(rs.getString("estado"));
        return f;
    }       
}
