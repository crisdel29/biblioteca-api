package pe.edu.idat.biblioteca.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Escribe un error 401/403 con el mismo formato ProblemDetail que el GlobalExceptionHandler.
 * Hace falta aquí porque esos errores ocurren en la cadena de filtros, antes de llegar a los controllers.
 */
final class JsonProblema
{
    private JsonProblema() { }

    static void escribir(HttpServletRequest request, HttpServletResponse response,
                         int status, String titulo, String detalle) throws IOException {
        String json = "{"
                + "\"type\":\"about:blank\","
                + "\"title\":\"" + escapar(titulo) + "\","
                + "\"status\":" + status + ","
                + "\"detail\":\"" + escapar(detalle) + "\","
                + "\"instance\":\"" + escapar(request.getRequestURI()) + "\""
                + "}";
        response.setStatus(status);
        response.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.getWriter().write(json);
    }

    private static String escapar(String s) {
        if (s == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (char c : s.toCharArray()) {
            switch (c) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                default -> {
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
                }
            }
        }
        return sb.toString();
    }
}
