/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.proyectofemjwt.service;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.mycompany.proyectofemjwt.dao.*;
import com.mycompany.proyectofemjwt.Model.*;
import com.mycompany.proyectofemjwt.exception.BusinessException;
import com.mycompany.proyectofemjwt.util.FormatoMoneda;
import java.io.ByteArrayOutputStream;
import java.time.format.DateTimeFormatter;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 *
 * @author Dilan
 */
@Service
public class PdfService {
    
    private final PrestamoDAO prestamoDAO;
    private final FirmaDAO firmaDAO;

    public PdfService(PrestamoDAO prestamoDAO, FirmaDAO firmaDAO) {
        this.prestamoDAO = prestamoDAO;
        this.firmaDAO = firmaDAO;
    }
    
    public byte[] generarPagarePdf(int idPrestamo){
        Prestamo prestamo = prestamoDAO.buscarPorId(idPrestamo)
                .orElseThrow(() -> new BusinessException("No se encontro el prestamo con ID: " + idPrestamo));
        
        if(!firmaDAO.tieneDobleFirmaPrestamo(idPrestamo)){
            throw new BusinessException("El prestamo debe tener las DOS firmas (empleado y gerente) para exportar el PDF");
        }
        
        List<Firma> firmas = firmaDAO.listarPorDocumento("prestamo", idPrestamo).stream()
                .filter(f -> "firmado".equalsIgnoreCase(f.getEstado()))
                .toList();
        
        try(ByteArrayOutputStream baos = new ByteArrayOutputStream()){
            Document document = new Document();
            PdfWriter.getInstance(document, baos);
            document.open();
            
            Font tituloFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16);
            Font subTituloFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12);
            Font normalFont = FontFactory.getFont(FontFactory.HELVETICA, 10);
            
            document.add(new Paragraph("FONDO DE EMPLEADOS FEM", tituloFont));
            document.add(new Paragraph("PAGARE y CONTRATO DE PRESTAMO #" + prestamo.getIdPrestamo(), subTituloFont));
            document.add(new Paragraph(" ", normalFont));
            
            document.add(new Paragraph("Solicitante: " + prestamo.getNombreEmpleado(), normalFont));
            document.add(new Paragraph("Tipo de Préstamo: " + prestamo.getNombreTipoPrestamo(), normalFont));
            document.add(new Paragraph("Monto aprobado: " + FormatoMoneda.formatear(prestamo.getMonto()), normalFont));
            document.add(new Paragraph("Plazo: " + prestamo.getPlazoMeses() + " mese", normalFont));
            document.add(new Paragraph("Tasa mensual: " + prestamo.getTasa() + "%", normalFont));
            document.add(new Paragraph("Cuota mensual: " + FormatoMoneda.formatear(prestamo.getCuotaMensual()), normalFont));
            document.add(new Paragraph("Estado actual: " + prestamo.getEstado().toUpperCase(), normalFont));
            document.add(new Paragraph("Fecha de solicitud: " + prestamo.getFechaSolicitud(), normalFont));
            document.add(new Paragraph(" ", normalFont));
            
            document.add(new Paragraph("BLOQUE DE FIRMAS DIGITALES (OTP WHATSAPP)", subTituloFont));
            document.add(new Paragraph(" ", normalFont));
            
            PdfPTable tabla = new PdfPTable(3);
            tabla.setWidthPercentage(100);
            tabla.addCell(new PdfPCell(new Phrase("Firmante", subTituloFont)));
            tabla.addCell(new PdfPCell(new Phrase("Fecha y hora", subTituloFont)));
            tabla.addCell(new PdfPCell(new Phrase("Codigo OTP", subTituloFont)));
            
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            for(Firma f : firmas){
                tabla.addCell(new PdfPCell(new Phrase(f.getFirmante().toUpperCase(), normalFont)));
                tabla.addCell(new PdfPCell(new Phrase(f.getFirmadoEl() != null ? f.getFirmadoEl().format(fmt) : "", normalFont)));
                tabla.addCell(new PdfPCell(new Phrase(f.getCodigoOtp(), normalFont)));
            }
            
            document.add(tabla);
            document.close();
            return baos.toByteArray();
        }catch(DocumentException | java.io.IOException ex){
            throw new BusinessException("Error al generar el documento PDF del prestamo.");
        }
    }
    
}
