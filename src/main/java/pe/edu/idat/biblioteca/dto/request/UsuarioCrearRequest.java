package pe.edu.idat.biblioteca.dto.request;

import jakarta.validation.constraints.*;
import pe.edu.idat.biblioteca.model.NombreRol;

import java.util.Set;

/** Alta de usuario hecha por un ADMIN: aquí sí se eligen los roles. */
public record UsuarioCrearRequest(
        @NotBlank(message = "El usuario es obligatorio")
        @Size(min = 4, max = 30, message = "El usuario debe tener entre 4 y 30 caracteres")
        @Pattern(regexp = "[A-Za-z0-9._-]+", message = "El usuario solo admite letras, números, punto, guion y guion bajo")
        String username,

        @NotBlank(message = "La contraseña es obligatoria")
        @Size(min = 8, max = 60, message = "La contraseña debe tener entre 8 y 60 caracteres")
        @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d).+$", message = "La contraseña debe tener al menos una letra y un número")
        String password,

        @NotBlank(message = "Los nombres son obligatorios")
        @Size(max = 60, message = "Los nombres admiten máximo 60 caracteres")
        String nombres,

        @NotBlank(message = "Los apellidos son obligatorios")
        @Size(max = 60, message = "Los apellidos admiten máximo 60 caracteres")
        String apellidos,

        @NotBlank(message = "El correo es obligatorio")
        @Email(message = "El correo no es válido")
        @Size(max = 100, message = "El correo admite máximo 100 caracteres")
        String correo,

        @NotBlank(message = "El código universitario es obligatorio")
        @Pattern(regexp = "^[A-Za-z]\\d{6,11}$", message = "El código universitario debe ser una letra seguida de 6 a 11 dígitos (ej. U20241234)")
        String codigoUniversitario,

        @NotEmpty(message = "Debe indicar al menos un rol")
        Set<@NotNull(message = "El rol no puede ser nulo") NombreRol> roles
) {
}
