package pe.edu.idat.biblioteca.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.annotation.Secured;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import pe.edu.idat.biblioteca.dto.request.CambiarEstadoRequest;
import pe.edu.idat.biblioteca.dto.request.CambiarPasswordRequest;
import pe.edu.idat.biblioteca.dto.request.CambiarRolesRequest;
import pe.edu.idat.biblioteca.dto.request.UsuarioCrearRequest;
import pe.edu.idat.biblioteca.dto.response.PrestamoResponse;
import pe.edu.idat.biblioteca.dto.response.RolResponse;
import pe.edu.idat.biblioteca.dto.response.UsuarioResponse;
import pe.edu.idat.biblioteca.service.PrestamoService;
import pe.edu.idat.biblioteca.service.UsuarioService;

import java.util.List;

/**
 * Gestión de cuentas. Se usan a propósito las dos anotaciones de método:
 * @Secured("ROLE_ADMIN") (rol con prefijo) y @PreAuthorize (expresiones SpEL, más flexible).
 */
@Tag(name = "5. Usuarios y roles", description = "Gestión de cuentas (ADMIN) y perfil propio")
@RestController
@RequiredArgsConstructor
public class UsuarioController
{
    private final UsuarioService usuarioService;
    private final PrestamoService prestamoService;

    @Operation(summary = "Crear usuario con roles (solo ADMIN)")
    @PostMapping("/api/usuarios")
    @ResponseStatus(HttpStatus.CREATED)
    @Secured("ROLE_ADMIN")
    public UsuarioResponse crear(@Valid @RequestBody UsuarioCrearRequest request) {
        return usuarioService.crear(request);
    }

    @Operation(summary = "Listar usuarios (solo ADMIN)")
    @GetMapping("/api/usuarios")
    @Secured("ROLE_ADMIN")
    public List<UsuarioResponse> listar() {
        return usuarioService.listar();
    }

    @Operation(summary = "Ver un usuario (solo ADMIN)")
    @GetMapping("/api/usuarios/{id}")
    @Secured("ROLE_ADMIN")
    public UsuarioResponse buscar(@PathVariable Long id) {
        return usuarioService.buscar(id);
    }

    @Operation(summary = "Historial de préstamos de un usuario (solo ADMIN)")
    @GetMapping("/api/usuarios/{id}/prestamos")
    @Secured("ROLE_ADMIN")
    public List<PrestamoResponse> prestamosDeUsuario(@PathVariable Long id) {
        return prestamoService.historialDeUsuario(id);
    }

    @Operation(summary = "Cambiar los roles de un usuario (solo ADMIN)")
    @PatchMapping("/api/usuarios/{id}/roles")
    @PreAuthorize("hasRole('ADMIN')")
    public UsuarioResponse cambiarRoles(@PathVariable Long id, @Valid @RequestBody CambiarRolesRequest request,
                                        Authentication auth) {
        return usuarioService.cambiarRoles(id, request.roles(), auth.getName());
    }

    @Operation(summary = "Activar o desactivar un usuario (solo ADMIN)")
    @PatchMapping("/api/usuarios/{id}/estado")
    @PreAuthorize("hasRole('ADMIN')")
    public UsuarioResponse cambiarEstado(@PathVariable Long id, @Valid @RequestBody CambiarEstadoRequest request,
                                         Authentication auth) {
        return usuarioService.cambiarEstado(id, request.activo(), auth.getName());
    }

    @Operation(summary = "Listar roles (solo ADMIN)")
    @GetMapping("/api/roles")
    @PreAuthorize("hasRole('ADMIN')")
    public List<RolResponse> roles() {
        return usuarioService.roles();
    }

    @Operation(summary = "Mi perfil")
    @GetMapping("/api/usuarios/me")
    @PreAuthorize("isAuthenticated()")
    public UsuarioResponse perfil(Authentication auth) {
        return usuarioService.perfil(auth.getName());
    }

    @Operation(summary = "Cambiar mi contraseña")
    @PutMapping("/api/usuarios/me/password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("isAuthenticated()")
    public void cambiarPassword(@Valid @RequestBody CambiarPasswordRequest request, Authentication auth) {
        usuarioService.cambiarPassword(auth.getName(), request);
    }
}
