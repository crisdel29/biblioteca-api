package pe.edu.idat.biblioteca.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import pe.edu.idat.biblioteca.dto.request.LoginRequest;
import pe.edu.idat.biblioteca.dto.request.RefreshRequest;
import pe.edu.idat.biblioteca.dto.request.RegistroRequest;
import pe.edu.idat.biblioteca.dto.response.AuthResponse;
import pe.edu.idat.biblioteca.dto.response.UsuarioResponse;
import pe.edu.idat.biblioteca.service.AuthService;

/** Endpoints públicos: iniciar sesión, renovar el token y registrarse como USUARIO. */
@Tag(name = "1. Autenticación", description = "Login, refresh token y registro público")
@SecurityRequirements        // en Swagger: estos endpoints no piden token
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController
{
    private final AuthService authService;

    @Operation(summary = "Iniciar sesión", description = "Devuelve el token de acceso (60 min) y el refresh token (7 días)")
    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @Operation(summary = "Renovar tokens", description = "Entrega tokens nuevos a partir del refresh token, sin pedir la contraseña")
    @PostMapping("/refresh")
    public AuthResponse refresh(@Valid @RequestBody RefreshRequest request) {
        return authService.refrescar(request);
    }

    @Operation(summary = "Registrarse", description = "Crea una cuenta de estudiante o docente con rol USUARIO")
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioResponse register(@Valid @RequestBody RegistroRequest request) {
        return authService.registrar(request);
    }
}
