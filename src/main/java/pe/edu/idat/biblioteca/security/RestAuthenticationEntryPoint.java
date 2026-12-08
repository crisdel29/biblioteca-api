package pe.edu.idat.biblioteca.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;

/** 401: la ruta exige autenticación y no llegó un token válido. */
@Component
public class RestAuthenticationEntryPoint implements AuthenticationEntryPoint
{
    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException ex)
            throws IOException {
        JsonProblema.escribir(request, response, 401, "No autenticado",
                "Falta el token, es inválido o está vencido. Inicia sesión en /api/auth/login");
    }
}
