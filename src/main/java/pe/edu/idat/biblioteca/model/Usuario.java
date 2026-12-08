package pe.edu.idat.biblioteca.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Tabla usuario. Estudiante, docente o bibliotecario.
 * Relaciones:
 *  - N:M con Rol (tabla usuario_rol). Los roles se cargan junto al usuario (EAGER) porque
 *    Spring Security los necesita en cada petición para decidir los permisos.
 *  - 1:N con Prestamo (lado inverso, solo navegación).
 */
@Entity
@Table(name = "usuario")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Usuario
{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 30, unique = true)
    private String username;

    /** Hash BCrypt, nunca la contraseña en texto plano. */
    @Column(nullable = false, length = 100)
    private String password;

    @Column(nullable = false, length = 60)
    private String nombres;

    @Column(nullable = false, length = 60)
    private String apellidos;

    @Column(nullable = false, length = 100, unique = true)
    private String correo;

    /** Código del carné universitario, por ejemplo U20241234. */
    @Column(name = "codigo_universitario", nullable = false, length = 12, unique = true)
    private String codigoUniversitario;

    @Column(nullable = false)
    private boolean activo;

    @Column(name = "fecha_creacion", nullable = false)
    private LocalDateTime fechaCreacion;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "usuario_rol",
            joinColumns = @JoinColumn(name = "usuario_id"),
            inverseJoinColumns = @JoinColumn(name = "rol_id"))
    @Builder.Default
    private Set<Rol> roles = new HashSet<>();

    @OneToMany(mappedBy = "usuario", fetch = FetchType.LAZY)
    @Builder.Default
    private List<Prestamo> prestamos = new ArrayList<>();

    /** true si el usuario tiene el rol indicado. */
    public boolean tieneRol(NombreRol nombre) {
        return roles.stream().anyMatch(r -> r.getNombre() == nombre);
    }
}
