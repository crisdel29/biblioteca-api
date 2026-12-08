package pe.edu.idat.biblioteca.dto.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import pe.edu.idat.biblioteca.model.NombreRol;

import java.util.Set;

/** Reemplaza los roles de un usuario (relación N:M usuario_rol). */
public record CambiarRolesRequest(
        @NotEmpty(message = "Debe indicar al menos un rol")
        Set<@NotNull(message = "El rol no puede ser nulo") NombreRol> roles
) {
}
