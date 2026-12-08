package pe.edu.idat.biblioteca.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Préstamo tal como lo ve el cliente de la API.
 * vencido y diasRetraso se calculan al momento de responder.
 */
public record PrestamoResponse(Long id, Long usuarioId, String usuario, String nombreUsuario,
                               Long libroId, String libro, String isbn,
                               LocalDate fechaPrestamo, LocalDate fechaVencimiento, LocalDate fechaDevolucion,
                               String estado, boolean vencido, int diasRetraso, BigDecimal multa,
                               String observacion) {
}
