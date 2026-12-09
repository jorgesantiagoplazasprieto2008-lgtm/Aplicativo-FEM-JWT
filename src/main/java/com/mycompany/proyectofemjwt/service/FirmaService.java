/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.proyectofemjwt.service;

import com.mycompany.proyectofemjwt.dao.*;
import com.mycompany.proyectofemjwt.Model.*;
import com.mycompany.proyectofemjwt.service.WhatsAppService;
import com.mycompany.proyectofemjwt.config.AppConfig;
import com.mycompany.proyectofemjwt.dtos.PrestamoFirma;
import com.mycompany.proyectofemjwt.exception.BusinessException;
import com.mycompany.proyectofemjwt.util.OtpGenerator;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Service;

/**
 *
 * @author Dilan
 */
@Service
public class FirmaService {

    private final FirmaDAO firmaDAO;
    private final PrestamoDAO prestamoDAO;
    private final EmpleadoDAO empleadoDAO;
    private final WhatsAppService whatsAppService;
    private final AppConfig appConfig;

    private final Map<Integer, Integer> intentosFallidos = new ConcurrentHashMap<>();

    public FirmaService(FirmaDAO firmaDAO, PrestamoDAO prestamosDAO, EmpleadoDAO empleadoDAO, WhatsAppService whatsAppService, AppConfig appConfig) {
        this.firmaDAO = firmaDAO;
        this.prestamoDAO = prestamosDAO;
        this.empleadoDAO = empleadoDAO;
        this.whatsAppService = whatsAppService;
        this.appConfig = appConfig;
    }

    public String enviarCodigoFirmaPrestamo(int idPrestamo, String firmante) {
        validarFirmante(firmante);
        Prestamo prestamo = prestamoDAO.buscarPorId(idPrestamo)
                .orElseThrow(() -> new BusinessException("No se encontró el préstamo con ID: " + idPrestamo));

        if ("aprobado".equalsIgnoreCase(prestamo.getEstado())) {
            throw new BusinessException("El prestamo ya se encuentra APROBADO");
        }

        firmaDAO.buscarPendiente("prestamo", idPrestamo, firmante).ifPresent(f -> firmaDAO.marcarVencido(f.getIdFirma()));

        String celular = obtenerCelularFirmante(prestamo, firmante);
        String codigo = OtpGenerator.generarCodigo6Digitos();

        Firma nuevaFirma = new Firma();
        nuevaFirma.setDocTipo("prestamo");
        nuevaFirma.setReferenciaId(idPrestamo);
        nuevaFirma.setFirmante(firmante.toLowerCase());
        nuevaFirma.setCodigoOtp(codigo);
        nuevaFirma.setEnviadoEl(LocalDateTime.now());
        nuevaFirma.setEstado("pendiente");

        firmaDAO.insertar(nuevaFirma);
        return whatsAppService.enviarCodigoOtp(celular, codigo, firmante);
    }

    public String validarYFirmarPrestamo(int idPrestamo, String firmante, String codigoIngresado) {
        validarFirmante(firmante);
        if (codigoIngresado == null || codigoIngresado.trim().isEmpty()) {
            throw new BusinessException("Debe ingresar el código OTP.");
        }

        Firma firma = firmaDAO.buscarPendiente("prestamo", idPrestamo, firmante.toLowerCase())
                .orElseThrow(() -> new BusinessException(
                "No hay una solicitud de firma pendiente para " + firmante + ". Solicite un código primero."));

        // RN-06: Verificar vigencia de 10 minutos
        long minutosTranscurridos = Duration.between(firma.getEnviadoEl(), LocalDateTime.now()).toMinutes();
        if (minutosTranscurridos > appConfig.getOtpVigenciaMinutos()) {
            firmaDAO.marcarVencido(firma.getIdFirma());
            intentosFallidos.remove(firma.getIdFirma());
            throw new BusinessException("Código vencido (superó los " + appConfig.getOtpVigenciaMinutos() + " minutos). Solicite uno nuevo.");
        }

        // RN-11: Verificar código y controlar máximo 3 intentos fallidos
        if (!firma.getCodigoOtp().equals(codigoIngresado.trim())) {
            int intentos = intentosFallidos.getOrDefault(firma.getIdFirma(), 0) + 1;
            intentosFallidos.put(firma.getIdFirma(), intentos);

            if (intentos >= appConfig.getOtpMaxIntentos()) {
                firmaDAO.marcarVencido(firma.getIdFirma());
                intentosFallidos.remove(firma.getIdFirma());
                String reenvio = enviarCodigoFirmaPrestamo(idPrestamo, firmante);
                throw new BusinessException("Código incorrecto (3 intentos fallidos). Se ha reenviado un nuevo código. " + reenvio);
            }
            throw new BusinessException("Código incorrecto. Intento " + intentos + " de " + appConfig.getOtpMaxIntentos() + ".");
        }

        // Firma válida: registrar fecha y hora
        firmaDAO.marcarFirmado(firma.getIdFirma(), LocalDateTime.now());
        intentosFallidos.remove(firma.getIdFirma());

        // RF-20 / RN-08: Si ya tiene las dos firmas (empleado y gerente), aprobar el préstamo
        if (firmaDAO.tieneDobleFirmaPrestamo(idPrestamo)) {
            prestamoDAO.cambiarEstado(idPrestamo, "aprobado");
            return "Firma registrada. ¡El préstamo #" + idPrestamo + " ya cuenta con las DOS firmas y quedó APROBADO!";
        }

        return "Firma de " + firmante + " registrada correctamente. Falta la otra firma para aprobar el préstamo.";
    }

    private void validarFirmante(String firmante) {
        if (firmante == null || (!"empleado".equalsIgnoreCase(firmante) && !"gerente".equalsIgnoreCase(firmante))) {
            throw new BusinessException("El firmante debe ser 'empleado' o 'gerente'.");
        }
    }

    private String obtenerCelularFirmante(Prestamo prestamo, String firmante) {
        if ("empleado".equalsIgnoreCase(firmante)) {
            return empleadoDAO.buscarPorId(prestamo.getIdEmpleado())
                    .map(Empleado::getCelular)
                    .orElseThrow(() -> new BusinessException("No se encontró el celular del empleado."));
        }

        return empleadoDAO.listarTodos(false).stream()
                .filter(e -> e.getNombreCargo() != null && e.getNombreCargo().toLowerCase().contains("gerente"))
                .map(Empleado::getCelular)
                .findFirst()
                .orElse(appConfig.getCallmebotPhone());
    }

    public List<Firma> listarFirmasPrestamo(int idPrestamo) {
        return firmaDAO.listarPorDocumento("prestamo", idPrestamo);
    }

    public List<PrestamoFirma> listarPrestamosConFirmas() {
    return prestamoDAO.listarTodos().stream().map(p -> {
        PrestamoFirma dto = new PrestamoFirma();
        dto.setIdPrestamo(p.getIdPrestamo());
        dto.setNombreEmpleado(p.getNombreEmpleado());
        dto.setNombreTipoPrestamo(p.getNombreTipoPrestamo());
        dto.setMonto(p.getMonto());
        dto.setPlazoMeses(p.getPlazoMeses());
        dto.setCuotaMensual(p.getCuotaMensual());
        dto.setEstado(p.getEstado());
        dto.setFechaSolicitud(p.getFechaSolicitud());

        // RN-08: dos firmas firmadas => préstamo aprobado
        List<Firma> firmas = firmaDAO.listarPorDocumento("prestamo", p.getIdPrestamo());
        dto.setFirmasEmpleado(firmas.stream()
                .anyMatch(f -> "empleado".equalsIgnoreCase(f.getFirmante())
                        && "firmado".equalsIgnoreCase(f.getEstado())));
        dto.setFirmasGerente(firmas.stream()
                .anyMatch(f -> "gerente".equalsIgnoreCase(f.getFirmante())
                        && "firmado".equalsIgnoreCase(f.getEstado())));

        return dto;
    }).toList();
}
}
