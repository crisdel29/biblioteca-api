package pe.edu.idat.biblioteca.dto.response;

/** Situación del usuario autenticado en la biblioteca. */
public record ResumenUsuarioResponse(String username, long prestamosActivos, long prestamosVencidos,
                                     long prestamosDisponibles) {
}
