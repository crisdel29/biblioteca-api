package pe.edu.idat.biblioteca.model;

import jakarta.persistence.*;
import lombok.*;

/**
 * Tabla libro. Un título del catálogo con su cantidad de ejemplares físicos.
 * Relaciones:
 *  - N:1 con Categoria.
 *  - 1:N con Prestamo (lado inverso, no se mapea aquí para no cargar el historial al leer el catálogo).
 * @Version activa el bloqueo optimista: si dos bibliotecarios prestan el último ejemplar al mismo tiempo,
 * la segunda transacción falla en lugar de dejar ejemplaresDisponibles en negativo.
 */
@Entity
@Table(name = "libro")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Libro
{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 13, unique = true)
    private String isbn;

    @Column(nullable = false, length = 150)
    private String titulo;

    @Column(nullable = false, length = 100)
    private String autor;

    @Column(nullable = false, length = 80)
    private String editorial;

    @Column(name = "anio_publicacion", nullable = false)
    private Integer anioPublicacion;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "categoria_id", nullable = false)
    private Categoria categoria;

    @Column(name = "ejemplares_totales", nullable = false)
    private Integer ejemplaresTotales;

    @Column(name = "ejemplares_disponibles", nullable = false)
    private Integer ejemplaresDisponibles;

    @Column(nullable = false)
    private boolean activo;

    @Version
    private Long version;
}
