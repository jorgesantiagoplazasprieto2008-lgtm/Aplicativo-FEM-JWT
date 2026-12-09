/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.proyectofemjwt.service;

import com.mycompany.proyectofemjwt.Model.Empleado;
import com.mycompany.proyectofemjwt.Model.Firma;
import com.mycompany.proyectofemjwt.config.AppConfig;
import com.mycompany.proyectofemjwt.dao.EmpleadoDAO;
import com.mycompany.proyectofemjwt.dao.FirmaDAO;
import com.mycompany.proyectofemjwt.exception.BusinessException;
import com.mycompany.proyectofemjwt.util.OtpGenerator;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Service;

/**
 *
 * @author Usuario
 */
@Service
public class ActualizacionDatosService {

    private static final String DOC_TIPO = "actualizacion_datos";
    private static final String FIRMANTE = "empleado";
    private final EmpleadoDAO empleadoDAO;
    private final EmpleadoService empleadoService;
    private final FirmaDAO firmaDAO;
    private final WhatsAppService whatsAppService;
    private final AppConfig appConfig;
    private final Map<Integer, Empleado> cambiosPendientes = new ConcurrentHashMap<>();
    private final Map<Integer, Integer> intentosFallidos = new ConcurrentHashMap<>();

    public ActualizacionDatosService(EmpleadoDAO empleadoDAO, EmpleadoService empleadoService, FirmaDAO firmaDAO, WhatsAppService whatsAppService, AppConfig appConfig) {
        this.empleadoDAO = empleadoDAO;
        this.empleadoService = empleadoService;
        this.firmaDAO = firmaDAO;
        this.whatsAppService = whatsAppService;
        this.appConfig = appConfig;
    }

    public String solicitarActualizacion(int idEmpleado, Empleado nuevosDatos) {
        Empleado actual = empleadoDAO.buscarPorId(idEmpleado)
                .orElseThrow(() -> new BusinessException("No se encontró el empleado con ID: " + idEmpleado));
        if (!actual.isActivo()) {
            throw new BusinessException("No se pueden actualizar datos de un empleado inactivo.");
        }
        nuevosDatos.setIdEmpleado(idEmpleado);
        nuevosDatos.setActivo(actual.isActivo());
        empleadoService.validarActualizacion(nuevosDatos);
        cambiosPendientes.put(idEmpleado, nuevosDatos);
        return generarYEnviarOtp(idEmpleado, actual.getCelular());
    }

    public String reenviarCodigoOtp(int idEmpleado) {
        if (!cambiosPendientes.containsKey(idEmpleado)) {
            throw new BusinessException("No hay una actualización de datos pendiente de firma para este empleado.");
        }
        Empleado actual = empleadoDAO.buscarPorId(idEmpleado)
                .orElseThrow(() -> new BusinessException("No se encontró el empleado con ID: " + idEmpleado));
        return generarYEnviarOtp(idEmpleado, actual.getCelular());
    }

    public String confirmarActualizacion(int idEmpleado, String codigoIngresado) {
        if (codigoIngresado == null || codigoIngresado.trim().isEmpty()) {
            throw new BusinessException("Debe ingresar el código OTP enviado por WhatsApp.");
        }
        Empleado datosPendientes = cambiosPendientes.get(idEmpleado);
        if (datosPendientes == null) {
            throw new BusinessException("No existe una actualización pendiente de firma. Edite los datos y solicite el código primero.");
        }
        Firma firma = firmaDAO.buscarPendiente(DOC_TIPO, idEmpleado, FIRMANTE)
                .orElseThrow(() -> new BusinessException("No hay una firma pendiente activa. Solicite un nuevo código OTP."));
        // RN-06: Vigencia máxima (10 minutos)
        if (OtpGenerator.estaVencido(firma.getEnviadoEl(), appConfig.getOtpVigenciaMinutos())) {
            firmaDAO.marcarVencido(firma.getIdFirma());
            intentosFallidos.remove(firma.getIdFirma());
            throw new BusinessException("Código vencido (superó los " + appConfig.getOtpVigenciaMinutos() + " minutos). Presione 'Reenviar Código OTP'.");
        }
        if (!firma.getCodigoOtp().equals(codigoIngresado.trim())) {
            int intentos = intentosFallidos.getOrDefault(firma.getIdFirma(), 0) + 1;
            intentosFallidos.put(firma.getIdFirma(), intentos);
            if (intentos >= appConfig.getOtpMaxIntentos()) {
                firmaDAO.marcarVencido(firma.getIdFirma());
                intentosFallidos.remove(firma.getIdFirma());
                String reenvio = reenviarCodigoOtp(idEmpleado);
                throw new BusinessException("Código incorrecto (3 intentos fallidos). Se reenvió un nuevo código. " + reenvio);
            }
            throw new BusinessException("Código incorrecto. Intento " + intentos + " de " + appConfig.getOtpMaxIntentos() + ".");
        }
        firmaDAO.marcarFirmado(firma.getIdFirma(), LocalDateTime.now());
        intentosFallidos.remove(firma.getIdFirma());
        // RF-15 / RN-07: Aplicar la actualización en la tabla empleado y limpiar pendiente
        empleadoService.actualizarEmpleado(datosPendientes);
        cambiosPendientes.remove(idEmpleado);
        return "Firma OTP verificada. Los datos del empleado quedaron actualizados correctamente.";
    }

    public EstadoActualizacion consultarEstado(int idEmpleado) {
        Empleado pendiente = cambiosPendientes.get(idEmpleado);
        List<Firma> historial = firmaDAO.listarPorDocumento(DOC_TIPO, idEmpleado);
        return new EstadoActualizacion(pendiente != null, pendiente, historial);
    }

    private String generarYEnviarOtp(int idEmpleado, String celularActual) {
        firmaDAO.buscarPendiente(DOC_TIPO, idEmpleado, FIRMANTE)
                .ifPresent(f -> {
                    firmaDAO.marcarVencido(f.getIdFirma());
                    intentosFallidos.remove(f.getIdFirma());
                });
        String codigo = OtpGenerator.generarCodigo6Digitos();
        Firma nuevaFirma = new Firma();
        nuevaFirma.setDocTipo(DOC_TIPO);
        nuevaFirma.setReferenciaId(idEmpleado);
        nuevaFirma.setFirmante(FIRMANTE);
        nuevaFirma.setCodigoOtp(codigo);
        nuevaFirma.setEnviadoEl(LocalDateTime.now());
        nuevaFirma.setEstado("pendiente");
        firmaDAO.insertar(nuevaFirma);
        return whatsAppService.enviarCodigoOtp(celularActual, codigo, FIRMANTE);
    }

    public record EstadoActualizacion(boolean tienePendiente, Empleado datosPendientes, List<Firma> historialFirmas) {}
}

    
