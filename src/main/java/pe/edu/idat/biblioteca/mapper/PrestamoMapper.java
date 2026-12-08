package pe.edu.idat.biblioteca.mapper;

import org.springframework.stereotype.Component;
import pe.edu.idat.biblioteca.dto.response.PrestamoResponse;
import pe.edu.idat.biblioteca.model.EstadoPrestamo;
import pe.edu.idat.biblioteca.model.Prestamo;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * Mapper escrito a mano porque calcula datos que no están en la tabla:
 * si el préstamo está vencido y cuántos días de retraso lleva a la fecha de hoy.
 */
@Component
public class PrestamoMapper
{
    public PrestamoResponse toResponse(Prestamo p) {
        LocalDate hoy = LocalDate.now();
        boolean activo = p.getEstado() == EstadoPrestamo.ACTIVO;
        boolean vencido = activo && p.getFechaVencimiento().isBefore(hoy);

        int diasRetraso;
        if (activo) {
            diasRetraso = vencido ? (int) ChronoUnit.DAYS.between(p.getFechaVencimiento(), hoy) : 0;
        } else {
            diasRetraso = p.getDiasRetraso() == null ? 0 : p.getDiasRetraso();
        }

        return new PrestamoResponse(
                p.getId(),
                p.getUsuario().getId(),
                p.getUsuario().getUsername(),
                p.getUsuario().getNombres() + " " + p.getUsuario().getApellidos(),
                p.getLibro().getId(),
                p.getLibro().getTitulo(),
                p.getLibro().getIsbn(),
                p.getFechaPrestamo(),
                p.getFechaVencimiento(),
                p.getFechaDevolucion(),
                p.getEstado().name(),
                vencido,
                diasRetraso,
                p.getMulta(),
                p.getObservacion());
    }

    public List<PrestamoResponse> toResponseList(List<Prestamo> prestamos) {
        return prestamos.stream().map(this::toResponse).toList();
    }
}
