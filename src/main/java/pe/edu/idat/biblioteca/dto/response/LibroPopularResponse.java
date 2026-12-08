package pe.edu.idat.biblioteca.dto.response;

/** Resultado de la consulta JPQL de libros más prestados (proyección directa a record). */
public record LibroPopularResponse(Long libroId, String titulo, String autor, Long vecesPrestado) {
}
