package pe.edu.idat.biblioteca.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import pe.edu.idat.biblioteca.config.AppProperties;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.Optional;

/**
 * Crea y valida tokens JWT firmados con HS256. El secreto no está en el código: sale de la configuración.
 * Hay dos tipos de token (claim "tipo"):
 *  - access : se envía en cada petición (vida corta, 60 minutos por defecto). Lleva los roles.
 *  - refresh: solo sirve en POST /api/auth/refresh para obtener tokens nuevos (vida larga, 7 días).
 * El filtro JWT solo acepta tokens "access": un refresh robado no abre ningún endpoint.
 */
@Service
public class JwtService
{
    static final String CLAIM_TIPO = "tipo";
    static final String CLAIM_ROLES = "roles";
    static final String TIPO_ACCESS = "access";
    static final String TIPO_REFRESH = "refresh";

    private final SecretKey key;
    private final Duration expiracion;
    private final Duration expiracionRefresh;

    public JwtService(AppProperties props) {
        String secreto = props.jwt().secret();
        if (secreto == null || secreto.getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalStateException("app.jwt.secret debe tener al menos 32 caracteres");
        }
        this.key = Keys.hmacShaKeyFor(secreto.getBytes(StandardCharsets.UTF_8));
        this.expiracion = Duration.ofMinutes(props.jwt().expiracionMinutos() > 0 ? props.jwt().expiracionMinutos() : 60);
        long refresh = props.jwt().refreshExpiracionMinutos();
        this.expiracionRefresh = Duration.ofMinutes(refresh > 0 ? refresh : 7 * 24 * 60);
    }

    /** Token de acceso: usuario (subject) + roles. */
    public String generar(UserDetails user) {
        List<String> roles = user.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .map(a -> a.replace("ROLE_", ""))
                .sorted()
                .toList();
        Instant ahora = Instant.now();
        return Jwts.builder()
                .subject(user.getUsername())
                .claim(CLAIM_TIPO, TIPO_ACCESS)
                .claim(CLAIM_ROLES, roles)
                .issuedAt(Date.from(ahora))
                .expiration(Date.from(ahora.plus(expiracion)))
                .signWith(key)
                .compact();
    }

    /** Refresh token: solo el usuario y el tipo; no sirve para llamar a la API. */
    public String generarRefresh(UserDetails user) {
        Instant ahora = Instant.now();
        return Jwts.builder()
                .subject(user.getUsername())
                .claim(CLAIM_TIPO, TIPO_REFRESH)
                .issuedAt(Date.from(ahora))
                .expiration(Date.from(ahora.plus(expiracionRefresh)))
                .signWith(key)
                .compact();
    }

    /** Usuario de un token de ACCESO válido; vacío si está vencido, alterado, mal formado o es un refresh. */
    public Optional<String> usernameDe(String token) {
        return usernameSiEsDeTipo(token, TIPO_ACCESS);
    }

    /** Usuario de un REFRESH token válido; vacío en cualquier otro caso. */
    public Optional<String> usernameDeRefresh(String token) {
        return usernameSiEsDeTipo(token, TIPO_REFRESH);
    }

    public long expiracionEnSegundos() {
        return expiracion.toSeconds();
    }

    private Optional<String> usernameSiEsDeTipo(String token, String tipoEsperado) {
        try {
            Claims c = Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
            if (!tipoEsperado.equals(c.get(CLAIM_TIPO, String.class))) {
                return Optional.empty();
            }
            return Optional.ofNullable(c.getSubject());
        } catch (JwtException | IllegalArgumentException e) {
            return Optional.empty();
        }
    }
}
