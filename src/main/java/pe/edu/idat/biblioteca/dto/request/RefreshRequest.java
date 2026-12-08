package pe.edu.idat.biblioteca.dto.request;

import jakarta.validation.constraints.NotBlank;

/** Pide tokens nuevos usando el refresh token recibido en el login. */
public record RefreshRequest(
        @NotBlank(message = "El refresh token es obligatorio") String refreshToken
) {
}
