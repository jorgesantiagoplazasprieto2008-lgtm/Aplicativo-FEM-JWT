/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.proyectofemjwt.controller;

import com.mycompany.proyectofemjwt.Model.*;
import com.mycompany.proyectofemjwt.dtos.PrestamoFirma;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.mycompany.proyectofemjwt.service.*;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

/**
 *
 * @author Dilan
 */
@RestController
@RequestMapping("/api/firmas")
public class FirmasController {

    private final FirmaService firmaService;
    private final PdfService pdfService;

    public FirmasController(FirmaService firmaService, PdfService pdfService) {
        this.firmaService = firmaService;
        this.pdfService = pdfService;
    }

    @GetMapping("/prestamos")
    public List<PrestamoFirma> listarPrestamo() {
        return firmaService.listarPrestamosConFirmas();
    }

    @GetMapping("/prestamo/{id}")
    public List<Firma> listarFirmas(@PathVariable int id) {
        return firmaService.listarFirmasPrestamo(id);
    }

    @PostMapping("/prestamo/{id}/enviar")
    public ResponseEntity<Map<String, String>> enviarCodigo(@PathVariable int id, @RequestParam String firmante) {
        String resultado = firmaService.enviarCodigoFirmaPrestamo(id, firmante);
        return ResponseEntity.ok(Map.of("mensaje", resultado));
    }

    @PostMapping("prestamo/{id}/validar")
    public ResponseEntity<Map<String, String>> validarFirma(@PathVariable int id, @RequestBody Map<String, String> body) {
        String firmante = body.get("firmante");
        String codigo = body.get("codigo");
        String resultado = firmaService.validarYFirmarPrestamo(id, firmante, codigo);
        return ResponseEntity.ok(Map.of("mensaje", resultado));
    }

    @GetMapping("/prestamo/{id}/pdf")
    public ResponseEntity<byte[]> descargarPdf(@PathVariable int id) {
        byte[] pdfBytes = pdfService.generarPagarePdf(id);
        return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=pagare_prestamo_" + id + ".pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdfBytes);
    }

}
