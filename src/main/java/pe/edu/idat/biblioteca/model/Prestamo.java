package pe.edu.idat.biblioteca.model;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Tabla prestamo. Registra que un usuario se lleva un ejemplar de un libro y cuándo lo devuelve.
 * Relaciones:
 *  - N:1 con Usuario (quien recibe el libro).
 *  - N:1 con Libro.
 *  - N:1 con Usuario (bibliotecario ADMIN que registró el préstamo; auditoría).
 * "Vencido" no se guarda: se calcula (estado ACTIVO y fecha de vencimiento ya pasada).
 */
@Entity
@Table(name = "prestamo", indexes = {
        @Index(name = "ix_prestamo_usuario_estado", columnList = "usuario_id, estado"),
        @Index(name = "ix_prestamo_vencimiento", columnList = "fecha_vencimiento")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Prestamo
{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "libro_id", nullable = false)
    private Libro libro;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "registrado_por_id")
    private Usuario registradoPor;

    @Column(name = "fecha_prestamo", nullable = false)
    private LocalDate fechaPrestamo;

    @Column(name = "fecha_vencimiento", nullable = false)
    private LocalDate fechaVencimiento;

    @Column(name = "fecha_devolucion")
    private LocalDate fechaDevolucion;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private EstadoPrestamo estado;

    /** Días de atraso al devolver (0 si se devolvió a tiempo). */
    @Column(name = "dias_retraso")
    private Integer diasRetraso;

    /** Multa calculada al devolver: días de retraso x multa por día. */
    @Column(precision = 8, scale = 2)
    private BigDecimal multa;

    @Column(length = 200)
    private String observacion;

    @Column(name = "fecha_registro", nullable = false)
    private LocalDateTime fechaRegistro;
}
