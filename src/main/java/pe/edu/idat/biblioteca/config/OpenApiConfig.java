package pe.edu.idat.biblioteca.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Swagger UI en http://localhost:8080/swagger-ui.html (botón Authorize para pegar el token JWT). */
@Configuration
public class OpenApiConfig
{
    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info().title("Biblioteca Universitaria API").version("1.0")
                        .description("Catálogo de libros, préstamos y devoluciones con Spring Security y JWT. "
                                + "Inicia sesión en POST /api/auth/login y pega el token en Authorize."))
                .addSecurityItem(new SecurityRequirement().addList("bearerAuth"))
                .components(new Components().addSecuritySchemes("bearerAuth",
                        new SecurityScheme().type(SecurityScheme.Type.HTTP).scheme("bearer").bearerFormat("JWT")));
    }
}
