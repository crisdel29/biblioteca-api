package pe.edu.idat.biblioteca.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.idat.biblioteca.model.Categoria;

import java.util.List;

public interface CategoriaRepository extends JpaRepository<Categoria, Long>
{
    boolean existsByNombreIgnoreCase(String nombre);

    List<Categoria> findAllByOrderByNombreAsc();
}
