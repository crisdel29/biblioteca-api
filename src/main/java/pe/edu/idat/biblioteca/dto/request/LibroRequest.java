package pe.edu.idat.biblioteca.dto.request;

import jakarta.validation.constraints.*;
import pe.edu.idat.biblioteca.validation.AnioNoFuturo;
import pe.edu.idat.biblioteca.validation.TituloDistintoDeAutor;

/** Alta o edición de un libro (solo ADMIN). Combina validaciones estándar y dos personalizadas. */
@TituloDistintoDeAutor
public record LibroRequest(
        @NotBlank(message = "El ISBN es obligatorio")
        @Pattern(regexp = "^(\\d{9}[\\dX]|97[89]\\d{10})$", message = "El ISBN debe tener 10 caracteres o 13 dígitos (empieza con 978 o 979), sin guiones")
        String isbn,

        @NotBlank(message = "El título es obligatorio")
        @Size(max = 150, message = "El título admite máximo 150 caracteres")
        String titulo,

        @NotBlank(message = "El autor es obligatorio")
        @Size(max = 100, message = "El autor admite máximo 100 caracteres")
        String autor,

        @NotBlank(message = "La editorial es obligatoria")
        @Size(max = 80, message = "La editorial admite máximo 80 caracteres")
        String editorial,

        @NotNull(message = "El año de publicación es obligatorio")
        @Min(value = 1450, message = "El año de publicación no puede ser anterior a 1450")
        @AnioNoFuturo
        Integer anioPublicacion,

        @NotNull(message = "La categoría es obligatoria")
        @Positive(message = "La categoría no es válida")
        Long categoriaId,

        @NotNull(message = "La cantidad de ejemplares es obligatoria")
        @Min(value = 1, message = "Debe haber al menos 1 ejemplar")
        @Max(value = 500, message = "Como máximo 500 ejemplares por título")
        Integer ejemplaresTotales
) {
}
