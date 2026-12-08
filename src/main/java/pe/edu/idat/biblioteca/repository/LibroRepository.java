package pe.edu.idat.biblioteca.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pe.edu.idat.biblioteca.model.Libro;

import java.util.Optional;

public interface LibroRepository extends JpaRepository<Libro, Long>
{
    boolean existsByIsbn(String isbn);

    boolean existsByIsbnAndIdNot(String isbn, Long id);

    long countByCategoriaId(Long categoriaId);

    /** Trae el libro junto con su categoría en una sola consulta (evita LazyInitializationException). */
    @EntityGraph(attributePaths = "categoria")
    Optional<Libro> findWithCategoriaById(Long id);

    /**
     * Búsqueda del catálogo con filtros opcionales y paginación (JPQL).
     * texto: patrón "%...%" en minúsculas que se busca en título, autor o ISBN ("%" = todos).
     * categoriaId: 0 = todas las categorías.
     */
    @EntityGraph(attributePaths = "categoria")
    @Query(value = """
            select l from Libro l
            where l.activo = true
              and (lower(l.titulo) like :texto or lower(l.autor) like :texto or lower(l.isbn) like :texto)
              and (:categoriaId = 0L or l.categoria.id = :categoriaId)
              and (:soloDisponibles = false or l.ejemplaresDisponibles > 0)
            """,
            countQuery = """
            select count(l) from Libro l
            where l.activo = true
              and (lower(l.titulo) like :texto or lower(l.autor) like :texto or lower(l.isbn) like :texto)
              and (:categoriaId = 0L or l.categoria.id = :categoriaId)
              and (:soloDisponibles = false or l.ejemplaresDisponibles > 0)
            """)
    Page<Libro> buscar(@Param("texto") String texto,
                       @Param("categoriaId") long categoriaId,
                       @Param("soloDisponibles") boolean soloDisponibles,
                       Pageable pageable);
}
