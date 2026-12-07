/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.proyectofemjwt.service;

import com.mycompany.proyectofemjwt.config.AppConfig;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import org.springframework.stereotype.Service;

/**
 *
 * @author Dilan
 */
@Service
public class WhatsAppService {
    
    private final AppConfig config;
    private final HttpClient httpClient;

    public WhatsAppService(AppConfig config, HttpClient httpClient) {
        this.config = config;
        this.httpClient = httpClient;
    }
    
    public String enviarCodigoOtp(String celular, String codigoOtp, String firmante){
        String mensaje = "Su codigo FEM para firmar como " + firmante + " es: " + codigoOtp;
        String provider = config.getWhatsappProvider();
        
        if("CALLMEBOT".equalsIgnoreCase(provider)){
            enviarPorCallMeBot(celular, mensaje);
            return "Codigo enviado por WhatsApp (CallMeBot) al celular " + celular;
        }
        
        System.out.println("-------------------------------------------------------------------");
        System.out.println("    WhatsApp simulado para:" + celular + " (" + firmante + ")");
        System.out.println("    Mensaje: " + mensaje);
        System.out.println("-------------------------------------------------------------------");
        return "Modo simulado: codigo generardo (" + codigoOtp + ") para " + celular;
    }
    
    private void enviarPorCallMeBot(String celular, String mensaje) {
        try {
            String phone = (celular != null && !celular.isBlank()) ? celular : config.getCallmebotPhone();
            String encodedMsg = URLEncoder.encode(mensaje, StandardCharsets.UTF_8);
            String url = "https://api.callmebot.com/whatsapp.php?phone=" + phone
                    + "&text=" + encodedMsg
                    + "&apikey=" + config.getCallmebotApikey();

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url).create(url))
                    .GET()
                    .build();

            httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (Exception ex) {
            System.err.println("Advertencia CallMeBot: " + ex.getMessage());
        }
    }    
}
