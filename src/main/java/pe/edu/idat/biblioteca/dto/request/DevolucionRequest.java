package pe.edu.idat.biblioteca.dto.request;

import jakarta.validation.constraints.Size;

/** Cuerpo opcional al registrar una devolución (por ejemplo, estado del ejemplar). */
public record DevolucionRequest(
        @Size(max = 200, message = "La observación admite máximo 200 caracteres")
        String observacion
) {
}
