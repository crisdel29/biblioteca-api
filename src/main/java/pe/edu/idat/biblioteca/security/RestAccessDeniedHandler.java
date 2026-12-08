package pe.edu.idat.biblioteca.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

/** 403: el usuario está autenticado pero su rol no tiene permiso para esa ruta. */
@Component
public class RestAccessDeniedHandler implements AccessDeniedHandler
{
    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response, AccessDeniedException ex)
            throws IOException {
        JsonProblema.escribir(request, response, 403, "Acceso denegado",
                "Tu rol no tiene permiso para esta operación");
    }
}
