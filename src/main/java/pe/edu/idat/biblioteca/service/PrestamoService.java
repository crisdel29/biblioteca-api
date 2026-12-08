package pe.edu.idat.biblioteca.service;

import pe.edu.idat.biblioteca.dto.request.DevolucionRequest;
import pe.edu.idat.biblioteca.dto.request.PrestamoRequest;
import pe.edu.idat.biblioteca.dto.response.PrestamoResponse;
import pe.edu.idat.biblioteca.dto.response.ResumenUsuarioResponse;
import pe.edu.idat.biblioteca.model.EstadoPrestamo;

import java.util.List;

public interface PrestamoService
{
    /** Registra el préstamo de un libro a un usuario (lo hace un ADMIN). */
    PrestamoResponse registrar(PrestamoRequest request, String usernameAdmin);

    /** Registra la devolución: libera el ejemplar y calcula retraso y multa. */
    PrestamoResponse devolver(Long id, DevolucionRequest request);

    PrestamoResponse buscar(Long id);

    List<PrestamoResponse> listar(EstadoPrestamo estado);

    List<PrestamoResponse> vencidos();

    List<PrestamoResponse> historialDeUsuario(Long usuarioId);

    /** Historial del usuario autenticado (opcionalmente filtrado por estado). */
    List<PrestamoResponse> misPrestamos(String username, EstadoPrestamo estado);

    ResumenUsuarioResponse miResumen(String username);
}
