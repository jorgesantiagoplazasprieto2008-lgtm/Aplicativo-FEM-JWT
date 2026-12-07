/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.proyectofemjwt.Model;

import java.math.BigDecimal;
import java.util.List;

/**
 *
 * @author Usuario
 */
public class EstadoCuenta {
    private final Afiliacion afiliacion;
    private final List<Prestamo> prestamosVigentes;
    private final BigDecimal totalCuotasVigentes;
    private final BigDecimal compromisoMensualTotal;

    public EstadoCuenta(Afiliacion afiliacion, List<Prestamo> prestamosVigentes, BigDecimal totalCuotasVigentes, BigDecimal compromisoMensualTotal) {
        this.afiliacion = afiliacion;
        this.prestamosVigentes = prestamosVigentes;
        this.totalCuotasVigentes = totalCuotasVigentes;
        this.compromisoMensualTotal = compromisoMensualTotal;
    }

    public Afiliacion getAfiliacion() {
        return afiliacion;
    }

    public List<Prestamo> getPrestamosVigentes() {
        return prestamosVigentes;
    }

    public BigDecimal getTotalCuotasVigentes() {
        return totalCuotasVigentes;
    }

    public BigDecimal getCompromisoMensualTotal() {
        return compromisoMensualTotal;
    }        
}
