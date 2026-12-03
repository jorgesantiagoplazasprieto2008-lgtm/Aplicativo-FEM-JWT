/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.proyectofemjwt.Model;

import java.time.LocalDateTime;

/**
 *
 * @author Usuario
 */
public class Firma {
    private Integer idFirma;
    private String docTipo;
    private Integer referenciaId;
    private String firmante;
    private String codigoOtp;
    private LocalDateTime enviadoEl;
    private LocalDateTime firmadoEl;
    private String estado;
           
    private int intentosFallidos;
    
    public Firma() {
        this.estado = "pendiente";
        this.enviadoEl = LocalDateTime.now();
        this.intentosFallidos = 0;
    }

    public Firma(Integer idFirma, String docTipo, Integer referenciaId, String firmante, String codigoOtp, LocalDateTime enviadoEl, LocalDateTime firmadoEl, String estado, int intentosFallidos) {
        this.idFirma = idFirma;
        this.docTipo = docTipo;
        this.referenciaId = referenciaId;
        this.firmante = firmante;
        this.codigoOtp = codigoOtp;
        this.enviadoEl = enviadoEl;
        this.firmadoEl = firmadoEl;
        this.estado = estado;
        this.intentosFallidos = 0;
    }

    public Integer getIdFirma() {
        return idFirma;
    }

    public void setIdFirma(Integer idFirma) {
        this.idFirma = idFirma;
    }

    public String getDocTipo() {
        return docTipo;
    }

    public void setDocTipo(String docTipo) {
        this.docTipo = docTipo;
    }

    public Integer getReferenciaId() {
        return referenciaId;
    }

    public void setReferenciaId(Integer referenciaId) {
        this.referenciaId = referenciaId;
    }

    public String getFirmante() {
        return firmante;
    }

    public void setFirmante(String firmante) {
        this.firmante = firmante;
    }

    public String getCodigoOtp() {
        return codigoOtp;
    }

    public void setCodigoOtp(String codigoOtp) {
        this.codigoOtp = codigoOtp;
    }

    public LocalDateTime getEnviadoEl() {
        return enviadoEl;
    }

    public void setEnviadoEl(LocalDateTime enviadoEl) {
        this.enviadoEl = enviadoEl;
    }

    public LocalDateTime getFirmadoEl() {
        return firmadoEl;
    }

    public void setFirmadoEl(LocalDateTime firmadoEl) {
        this.firmadoEl = firmadoEl;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public int getIntentosFallidos() {
        return intentosFallidos;
    }

    public void setIntentosFallidos(int intentosFallidos) {
        this.intentosFallidos = intentosFallidos;
    }
    
    @Override
    public String toString() {
        return "Firma [" + firmante + " - " + docTipo + " #" + referenciaId + " | Estado: " + estado + "]";             
    }
    
    
}
