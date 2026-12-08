package pe.edu.idat.biblioteca.dto.response;

public record LibroResponse(Long id, String isbn, String titulo, String autor, String editorial,
                            Integer anioPublicacion, String categoria, Integer ejemplaresTotales,
                            Integer ejemplaresDisponibles, boolean disponible) {
}
