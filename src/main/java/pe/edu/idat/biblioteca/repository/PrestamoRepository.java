package pe.edu.idat.biblioteca.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pe.edu.idat.biblioteca.dto.response.LibroPopularResponse;
import pe.edu.idat.biblioteca.model.EstadoPrestamo;
import pe.edu.idat.biblioteca.model.Prestamo;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface PrestamoRepository extends JpaRepository<Prestamo, Long>
{
    // ---------- consultas derivadas (Spring Data arma el SQL a partir del nombre) ----------

    /** Historial de un usuario, del más reciente al más antiguo. */
    @EntityGraph(attributePaths = {"libro", "usuario"})
    List<Prestamo> findByUsuarioUsernameIgnoreCaseOrderByFechaPrestamoDescIdDesc(String username);

    @EntityGraph(attributePaths = {"libro", "usuario"})
    List<Prestamo> findByUsuarioUsernameIgnoreCaseAndEstadoOrderByFechaPrestamoDescIdDesc(String username,
                                                                                          EstadoPrestamo estado);

    @EntityGraph(attributePaths = {"libro", "usuario"})
    List<Prestamo> findByUsuarioIdOrderByFechaPrestamoDescIdDesc(Long usuarioId);

    @EntityGraph(attributePaths = {"libro", "usuario"})
    List<Prestamo> findByEstadoOrderByFechaVencimientoAsc(EstadoPrestamo estado);

    @EntityGraph(attributePaths = {"libro", "usuario"})
    List<Prestamo> findAllByOrderByFechaPrestamoDescIdDesc();

    @EntityGraph(attributePaths = {"libro", "usuario", "registradoPor"})
    Optional<Prestamo> findDetalleById(Long id);

    long countByUsuarioIdAndEstado(Long usuarioId, EstadoPrestamo estado);

    long countByLibroIdAndEstado(Long libroId, EstadoPrestamo estado);

    boolean existsByUsuarioIdAndLibroIdAndEstado(Long usuarioId, Long libroId, EstadoPrestamo estado);

    boolean existsByUsuarioIdAndEstadoAndFechaVencimientoBefore(Long usuarioId, EstadoPrestamo estado,
                                                                LocalDate fecha);

    boolean existsByIdAndUsuarioUsernameIgnoreCase(Long id, String username);

    long countByUsuarioUsernameIgnoreCaseAndEstado(String username, EstadoPrestamo estado);

    long countByUsuarioUsernameIgnoreCaseAndEstadoAndFechaVencimientoBefore(String username, EstadoPrestamo estado,
                                                                           LocalDate fecha);

    // ---------- consultas personalizadas JPQL ----------

    /** Préstamos vencidos: siguen ACTIVOS y su fecha de vencimiento ya pasó. */
    @Query("""
            select p from Prestamo p
            join fetch p.usuario u
            join fetch p.libro l
            where p.estado = pe.edu.idat.biblioteca.model.EstadoPrestamo.ACTIVO
              and p.fechaVencimiento < :hoy
            order by p.fechaVencimiento asc
            """)
    List<Prestamo> vencidos(@Param("hoy") LocalDate hoy);

    /** Ranking de libros más prestados (JOIN + GROUP BY + proyección directa a un DTO record). */
    @Query("""
            select new pe.edu.idat.biblioteca.dto.response.LibroPopularResponse(
                   l.id, l.titulo, l.autor, count(p))
            from Prestamo p join p.libro l
            group by l.id, l.titulo, l.autor
            order by count(p) desc, l.titulo asc
            """)
    List<LibroPopularResponse> librosMasPrestados(org.springframework.data.domain.Pageable pageable);
}
