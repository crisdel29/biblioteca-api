package pe.edu.idat.biblioteca.security;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import pe.edu.idat.biblioteca.repository.PrestamoRepository;

/**
 * Regla de acceso a nivel de registro, usada desde @PreAuthorize con el nombre "prestamoSeguridad":
 *   @PreAuthorize("hasRole('ADMIN') or @prestamoSeguridad.esDueno(#id, authentication.name)")
 * Un USUARIO solo puede ver sus propios préstamos aunque conozca el id de otro.
 */
@Component("prestamoSeguridad")
@RequiredArgsConstructor
public class PrestamoSeguridad
{
    private final PrestamoRepository prestamoRepository;

    public boolean esDueno(Long prestamoId, String username) {
        return prestamoId != null && username != null
                && prestamoRepository.existsByIdAndUsuarioUsernameIgnoreCase(prestamoId, username);
    }
}
