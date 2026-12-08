package pe.edu.idat.biblioteca.dto.response;

import java.time.LocalDateTime;
import java.util.List;

/** Datos públicos de un usuario. Nunca incluye la contraseña. */
public record UsuarioResponse(Long id, String username, String nombres, String apellidos, String correo,
                              String codigoUniversitario, List<String> roles, boolean activo,
                              LocalDateTime creadoEn) {
}
