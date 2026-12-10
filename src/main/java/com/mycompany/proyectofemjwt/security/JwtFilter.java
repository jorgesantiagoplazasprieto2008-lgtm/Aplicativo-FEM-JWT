package com.mycompany.proyectofemjwt.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Filtro HTTP que protege los endpoints /api/** exigiendo un JWT válido.
 */
@Component
public class JwtFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;

    public JwtFilter(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String path = request.getRequestURI();

        // Permitir rutas públicas (login y archivos estáticos del frontend)
        if (!path.startsWith("/api/") || path.equals("/api/auth/login")) {
            filterChain.doFilter(request, response);
            return;
        }

        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            responderNoAutorizado(response, "Acceso denegado: falta el token de autorización.");
            return;
        }

        String token = authHeader.substring(7);
        if (!jwtUtil.validarToken(token)) {
            responderNoAutorizado(response, "Token inválido o expirado. Inicie sesión nuevamente.");
            return;
        }

        // Guardar el documento del usuario autenticado en la petición por si un controlador lo necesita
        request.setAttribute("usuarioDocumento", jwtUtil.obtenerDocumento(token));
        request.setAttribute("usuarioRol", jwtUtil.obtenerRol(token)); 
        filterChain.doFilter(request, response);
    }

    private void responderNoAutorizado(HttpServletResponse response, String mensaje) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"error\": \"" + mensaje + "\"}");
    }
}