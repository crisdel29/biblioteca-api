package pe.edu.idat.biblioteca.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.idat.biblioteca.dto.request.LoginRequest;
import pe.edu.idat.biblioteca.dto.request.RefreshRequest;
import pe.edu.idat.biblioteca.dto.request.RegistroRequest;
import pe.edu.idat.biblioteca.dto.response.AuthResponse;
import pe.edu.idat.biblioteca.dto.response.UsuarioResponse;
import pe.edu.idat.biblioteca.exception.TokenInvalidoException;
import pe.edu.idat.biblioteca.mapper.UsuarioMapper;
import pe.edu.idat.biblioteca.model.NombreRol;
import pe.edu.idat.biblioteca.security.JwtService;
import pe.edu.idat.biblioteca.security.UsuarioDetailsService;
import pe.edu.idat.biblioteca.service.AuthService;

import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService
{
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UsuarioDetailsService detailsService;
    private final UsuarioServiceImpl usuarioService;
    private final UsuarioMapper usuarioMapper;

    @Override
    public AuthResponse login(LoginRequest request) {
        // clave incorrecta o usuario desactivado -> AuthenticationException -> 401 (GlobalExceptionHandler)
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password()));
        return emitirTokens((UserDetails) auth.getPrincipal());
    }

    @Override
    public AuthResponse refrescar(RefreshRequest request) {
        // debe ser un refresh token válido y vigente, y su usuario debe seguir existiendo y activo
        String username = jwtService.usernameDeRefresh(request.refreshToken())
                .orElseThrow(() -> new TokenInvalidoException("Refresh token inválido o vencido"));
        UserDetails user;
        try {
            user = detailsService.loadUserByUsername(username);
        } catch (UsernameNotFoundException e) {
            throw new TokenInvalidoException("Refresh token inválido o vencido");
        }
        if (!user.isEnabled()) {
            throw new TokenInvalidoException("El usuario está desactivado");
        }
        return emitirTokens(user);
    }

    @Override
    @Transactional
    public UsuarioResponse registrar(RegistroRequest r) {
        // el registro público siempre crea el rol USUARIO: nadie puede autoasignarse ADMIN
        return usuarioMapper.toResponse(usuarioService.guardar(r.username(), r.password(), r.nombres(),
                r.apellidos(), r.correo(), r.codigoUniversitario(), Set.of(NombreRol.USUARIO)));
    }

    private AuthResponse emitirTokens(UserDetails user) {
        List<String> roles = user.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .map(a -> a.replace("ROLE_", ""))
                .sorted()
                .toList();
        return new AuthResponse(jwtService.generar(user), jwtService.generarRefresh(user), "Bearer",
                jwtService.expiracionEnSegundos(), user.getUsername(), roles);
    }
}
