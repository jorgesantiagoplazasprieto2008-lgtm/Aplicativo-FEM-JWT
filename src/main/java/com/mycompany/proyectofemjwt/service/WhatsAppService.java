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
import java.util.Base64;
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
        
        if("TWILIO".equalsIgnoreCase(provider)){
            enviarPorTwilio(celular, mensaje);
            return "Codigo enviado por WhatsApp (Twilio) al celular " + celular;
        }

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
    
    private void enviarPorTwilio(String celular, String mensaje) {
        try {
            String accountSid = config.getTwilioAccountSid();
            String authToken = config.getTwilioAuthToken();
            String from = normalizarWhatsApp(config.getTwilioFrom());
            String to = normalizarWhatsApp(celular);

            if (accountSid.isBlank() || authToken.isBlank() || to.isBlank()) {
                System.err.println("Advertencia Twilio: faltan credenciales o numero destino.");
                return;
            }

            String url = "https://api.twilio.com/2010-04-01/Accounts/" + accountSid + "/Messages.json";
            String form = "From=" + URLEncoder.encode(from, StandardCharsets.UTF_8)
                    + "&To=" + URLEncoder.encode(to, StandardCharsets.UTF_8)
                    + "&Body=" + URLEncoder.encode(mensaje, StandardCharsets.UTF_8);

            String auth = Base64.getEncoder().encodeToString((accountSid + ":" + authToken).getBytes(StandardCharsets.UTF_8));

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Authorization", "Basic " + auth)
                    .header("Content-Type", "application/x-www-form-urlencoded")
                    .POST(HttpRequest.BodyPublishers.ofString(form))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 400) {
                System.err.println("Error Twilio (" + response.statusCode() + "): " + response.body());
            }
        } catch (Exception ex) {
            System.err.println("Advertencia Twilio: " + ex.getMessage());
        }
    }

    private String normalizarWhatsApp(String numero) {
        if (numero == null) {
            return "";
        }
        String limpio = numero.trim().replaceAll("[\\s-]", "");
        if (limpio.isEmpty()) {
            return "";
        }
        if (limpio.startsWith("whatsapp:")) {
            return limpio;
        }
        if (!limpio.startsWith("+")) {
            if (limpio.matches("^3\\d{9}$")) {
                limpio = "+57" + limpio;
            } else {
                limpio = "+" + limpio;
            }
        }
        return "whatsapp:" + limpio;
    }

    private void enviarPorCallMeBot(String celular, String mensaje) {
        try {
            String phone = (celular != null && !celular.isBlank()) ? celular : config.getCallmebotPhone();
            String encodedMsg = URLEncoder.encode(mensaje, StandardCharsets.UTF_8);
            String url = "https://api.callmebot.com/whatsapp.php?phone=" + phone
                    + "&text=" + encodedMsg
                    + "&apikey=" + config.getCallmebotApikey();

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .GET()
                    .build();

            httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (Exception ex) {
            System.err.println("Advertencia CallMeBot: " + ex.getMessage());
        }
    }    
}
