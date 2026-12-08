package pe.edu.idat.biblioteca.model;

import jakarta.persistence.*;
import lombok.*;

/**
 * Tabla rol. Catálogo de roles del sistema (ADMIN, USUARIO).
 * Se relaciona N:M con Usuario mediante la tabla intermedia usuario_rol.
 */
@Entity
@Table(name = "rol")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Rol
{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20, unique = true)
    private NombreRol nombre;

    @Column(nullable = false, length = 100)
    private String descripcion;
}
