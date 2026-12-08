package pe.edu.idat.biblioteca.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.math.BigDecimal;
import java.util.List;

/** Lee todas las propiedades que empiezan con "app." en application.properties (tipadas). */
@ConfigurationProperties(prefix = "app")
public record AppProperties(Jwt jwt, Cors cors, Admin admin, Prestamo prestamo, boolean cargarDatosDemo)
{
    /** expiracionMinutos: token de acceso. refreshExpiracionMinutos: refresh token. */
    public record Jwt(String secret, long expiracionMinutos, long refreshExpiracionMinutos) { }

    public record Cors(List<String> origenesPermitidos) { }

    /** Bibliotecario ADMIN que se crea al arrancar si todavía no existe (ver DataInitializer). */
    public record Admin(String username, String password, String correo) { }

    /**
     * Reglas de préstamo de la biblioteca.
     * diasPorDefecto: si el ADMIN no envía "dias". diasMaximos: tope permitido.
     * maxActivos: préstamos simultáneos por usuario. multaPorDia: soles por cada día de retraso.
     */
    public record Prestamo(int diasPorDefecto, int diasMaximos, int maxActivos, BigDecimal multaPorDia) { }
}
