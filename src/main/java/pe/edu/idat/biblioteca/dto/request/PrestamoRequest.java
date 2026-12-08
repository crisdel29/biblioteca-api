package pe.edu.idat.biblioteca.dto.request;

import jakarta.validation.constraints.*;

/**
 * Registro de préstamo (solo ADMIN). La fecha de préstamo es la de hoy; el vencimiento se calcula con "dias".
 * dias es opcional: si no se envía se usa el valor por defecto de application.properties.
 */
public record PrestamoRequest(
        @NotNull(message = "El usuario es obligatorio")
        @Positive(message = "El usuario no es válido")
        Long usuarioId,

        @NotNull(message = "El libro es obligatorio")
        @Positive(message = "El libro no es válido")
        Long libroId,

        @Min(value = 1, message = "El préstamo debe ser de al menos 1 día")
        @Max(value = 30, message = "El préstamo no puede superar los 30 días")
        Integer dias,

        @Size(max = 200, message = "La observación admite máximo 200 caracteres")
        String observacion
) {
}
