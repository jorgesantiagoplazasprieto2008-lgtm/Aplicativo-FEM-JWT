package com.mycompany.proyectofemjwt.util;

import com.mycompany.proyectofemjwt.Model.PlanPago;
import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

/**
 * Utilidad financiera para el cálculo de cuotas fijas y tabla de amortización
 * bajo el sistema francés (Sección 6.1 del taller FEM).
 */
public final class AmortizacionCalculadora {

    private static final MathContext MC = MathContext.DECIMAL128;
    private static final BigDecimal CIEN = new BigDecimal("100");

    private AmortizacionCalculadora() {
    }

    /**
     * Calcula la cuota mensual fija con la fórmula francesa:
     * cuota = monto * i / (1 - (1 + i)^(-n))
     *
     * @param monto Monto del préstamo (mayor a 0).
     * @param tasaMensualPorcentaje Tasa mensual en porcentaje (ej. 1.2 para 1.2%).
     * @param plazoMeses Número de cuotas en meses (mayor a 0).
     * @return Valor de la cuota mensual redondeada a 2 decimales.
     */
    public static BigDecimal calcularCuotaMensual(BigDecimal monto, BigDecimal tasaMensualPorcentaje, int plazoMeses) {
        validarParametros(monto, tasaMensualPorcentaje, plazoMeses);

        if (tasaMensualPorcentaje.compareTo(BigDecimal.ZERO) == 0) {
            return monto.divide(BigDecimal.valueOf(plazoMeses), 2, RoundingMode.HALF_UP);
        }

        // i = tasa / 100
        BigDecimal i = tasaMensualPorcentaje.divide(CIEN, MC);

        // (1 + i)^n usando precisión alta y luego inverso: (1 + i)^(-n) = 1 / (1 + i)^n
        BigDecimal unoMasI = BigDecimal.ONE.add(i, MC);
        BigDecimal factorPositivo = unoMasI.pow(plazoMeses, MC);
        BigDecimal factorNegativo = BigDecimal.ONE.divide(factorPositivo, MC);

        // denominador = 1 - (1 + i)^(-n)
        BigDecimal denominador = BigDecimal.ONE.subtract(factorNegativo, MC);

        // cuota = (monto * i) / denominador
        BigDecimal numerador = monto.multiply(i, MC);
        return numerador.divide(denominador, 2, RoundingMode.HALF_UP);
    }

    /**
     * Genera el plan de pagos completo (mes a mes) para un préstamo.
     *
     * @param idPrestamo ID del préstamo (puede ser null si es una simulación previa a guardar).
     * @param monto Monto solicitado.
     * @param tasaMensualPorcentaje Tasa mensual en porcentaje (ej. 1.2 para 1.2%).
     * @param plazoMeses Plazo en meses.
     * @return Lista ordenada de cuotas del plan de pagos.
     */
    public static List<PlanPago> generarPlanPagos(Integer idPrestamo, BigDecimal monto,
                                                  BigDecimal tasaMensualPorcentaje, int plazoMeses) {
        validarParametros(monto, tasaMensualPorcentaje, plazoMeses);

        BigDecimal cuotaFija = calcularCuotaMensual(monto, tasaMensualPorcentaje, plazoMeses);
        BigDecimal tasaDecimal = tasaMensualPorcentaje.divide(CIEN, MC);
        BigDecimal saldo = monto.setScale(2, RoundingMode.HALF_UP);

        List<PlanPago> plan = new ArrayList<>(plazoMeses);

        for (int mes = 1; mes <= plazoMeses; mes++) {
            BigDecimal interes = saldo.multiply(tasaDecimal, MC).setScale(2, RoundingMode.HALF_UP);
            BigDecimal abonoCapital;
            BigDecimal valorCuotaMes;

            if (mes == plazoMeses) {
                // Ajuste en la última cuota para que el saldo cierre exactamente en 0.00 por redondeos
                abonoCapital = saldo;
                valorCuotaMes = abonoCapital.add(interes).setScale(2, RoundingMode.HALF_UP);
                saldo = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
            } else {
                abonoCapital = cuotaFija.subtract(interes).setScale(2, RoundingMode.HALF_UP);
                valorCuotaMes = cuotaFija;
                saldo = saldo.subtract(abonoCapital).setScale(2, RoundingMode.HALF_UP);
            }

            PlanPago fila = new PlanPago();
            fila.setIdPrestamo(idPrestamo);
            fila.setNumeroCuota(mes);
            fila.setValorCuota(valorCuotaMes);
            fila.setInteres(interes);
            fila.setAbonoCapital(abonoCapital);
            fila.setSaldoRestante(saldo);

            plan.add(fila);
        }

        return plan;
    }

    private static void validarParametros(BigDecimal monto, BigDecimal tasaMensualPorcentaje, int plazoMeses) {
        if (monto == null || monto.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El monto del préstamo debe ser mayor a cero.");
        }
        if (tasaMensualPorcentaje == null || tasaMensualPorcentaje.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("La tasa de interés no puede ser negativa.");
        }
        if (plazoMeses <= 0) {
            throw new IllegalArgumentException("El plazo en meses debe ser mayor a cero.");
        }
    }
}