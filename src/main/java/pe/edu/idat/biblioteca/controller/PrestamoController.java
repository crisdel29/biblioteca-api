package pe.edu.idat.biblioteca.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.parameters.P;
import org.springframework.web.bind.annotation.*;
import pe.edu.idat.biblioteca.dto.request.DevolucionRequest;
import pe.edu.idat.biblioteca.dto.request.PrestamoRequest;
import pe.edu.idat.biblioteca.dto.response.PrestamoResponse;
import pe.edu.idat.biblioteca.dto.response.ResumenUsuarioResponse;
import pe.edu.idat.biblioteca.model.EstadoPrestamo;
import pe.edu.idat.biblioteca.service.PrestamoService;

import java.util.List;

/**
 * Préstamos y devoluciones.
 *  - Registrar préstamos y devoluciones, y ver todos: solo ADMIN (rúbrica: "Solo ADMIN puede registrar préstamos").
 *  - Historial propio: cualquier usuario autenticado (rúbrica: "USUARIO puede consultar su historial").
 *  - Ver un préstamo por id: ADMIN, o el USUARIO dueño de ese préstamo (regla a nivel de registro).
 */
@Tag(name = "4. Préstamos", description = "Préstamos, devoluciones e historial")
@RestController
@RequestMapping("/api/prestamos")
@RequiredArgsConstructor
public class PrestamoController
{
    private final PrestamoService prestamoService;

    @Operation(summary = "Registrar préstamo (solo ADMIN)",
            description = "Valida usuario activo, ejemplares disponibles, préstamos vencidos y límite de préstamos simultáneos")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public PrestamoResponse registrar(@Valid @RequestBody PrestamoRequest request, Authentication auth) {
        return prestamoService.registrar(request, auth.getName());
    }

    @Operation(summary = "Registrar devolución (solo ADMIN)", description = "Libera el ejemplar y calcula días de retraso y multa")
    @PatchMapping("/{id}/devolucion")
    @PreAuthorize("hasRole('ADMIN')")
    public PrestamoResponse devolver(@PathVariable Long id,
                                     @Valid @RequestBody(required = false) DevolucionRequest request) {
        return prestamoService.devolver(id, request);
    }

    @Operation(summary = "Listar préstamos (solo ADMIN)", description = "Filtro opcional: estado=ACTIVO o DEVUELTO")
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<PrestamoResponse> listar(@RequestParam(required = false) EstadoPrestamo estado) {
        return prestamoService.listar(estado);
    }

    @Operation(summary = "Préstamos vencidos sin devolver (solo ADMIN)")
    @GetMapping("/vencidos")
    @PreAuthorize("hasRole('ADMIN')")
    public List<PrestamoResponse> vencidos() {
        return prestamoService.vencidos();
    }

    @Operation(summary = "Mi historial de préstamos", description = "Filtro opcional: estado=ACTIVO o DEVUELTO")
    @GetMapping("/mis-prestamos")
    @PreAuthorize("hasAnyRole('ADMIN','USUARIO')")
    public List<PrestamoResponse> misPrestamos(@RequestParam(required = false) EstadoPrestamo estado,
                                               Authentication auth) {
        return prestamoService.misPrestamos(auth.getName(), estado);
    }

    @Operation(summary = "Mi situación: préstamos activos, vencidos y cuántos libros más puedo pedir")
    @GetMapping("/mi-resumen")
    @PreAuthorize("hasAnyRole('ADMIN','USUARIO')")
    public ResumenUsuarioResponse miResumen(Authentication auth) {
        return prestamoService.miResumen(auth.getName());
    }

    @Operation(summary = "Ver un préstamo (ADMIN o el dueño del préstamo)")
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or @prestamoSeguridad.esDueno(#id, authentication.name)")
    public PrestamoResponse buscar(@P("id") @PathVariable Long id) {
        return prestamoService.buscar(id);
    }
}
