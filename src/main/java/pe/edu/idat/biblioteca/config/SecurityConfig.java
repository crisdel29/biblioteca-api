package pe.edu.idat.biblioteca.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import pe.edu.idat.biblioteca.security.JwtAuthenticationFilter;
import pe.edu.idat.biblioteca.security.RestAccessDeniedHandler;
import pe.edu.idat.biblioteca.security.RestAuthenticationEntryPoint;

import static org.springframework.security.config.Customizer.withDefaults;

/**
 * Cadena de filtros de seguridad. Control de acceso en dos niveles:
 *  1) Por URL (aquí): qué rutas son públicas, cuáles exigen rol ADMIN y el resto exige estar autenticado.
 *  2) Por método (en los controllers): @PreAuthorize / @Secured para reglas finas, como
 *     "ADMIN o el dueño del préstamo".
 * API sin sesión (STATELESS): cada petición trae su token JWT; por eso CSRF va desactivado.
 */
@Configuration
@EnableMethodSecurity(securedEnabled = true)
@RequiredArgsConstructor
public class SecurityConfig
{
    private final JwtAuthenticationFilter jwtFilter;
    private final RestAuthenticationEntryPoint entryPoint;
    private final RestAccessDeniedHandler accessDeniedHandler;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(AbstractHttpConfigurer::disable)
            .cors(withDefaults())
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                // públicas: autenticación y documentación
                .requestMatchers("/api/auth/**", "/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()
                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                // solo ADMIN (además se repite con @PreAuthorize en cada método: defensa en profundidad)
                .requestMatchers("/api/usuarios/me", "/api/usuarios/me/**").authenticated()
                .requestMatchers("/api/usuarios/**", "/api/roles/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.POST, "/api/libros/**", "/api/categorias/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT, "/api/libros/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/api/libros/**").hasRole("ADMIN")
                // todo lo demás: cualquier usuario autenticado (ADMIN o USUARIO)
                .anyRequest().authenticated())
            .exceptionHandling(e -> e
                .authenticationEntryPoint(entryPoint)               // 401 en JSON
                .accessDeniedHandler(accessDeniedHandler))          // 403 en JSON
            .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration cfg) throws Exception {
        return cfg.getAuthenticationManager();
    }
}
