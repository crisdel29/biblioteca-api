package pe.edu.idat.biblioteca.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.idat.biblioteca.model.NombreRol;
import pe.edu.idat.biblioteca.model.Rol;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface RolRepository extends JpaRepository<Rol, Long>
{
    Optional<Rol> findByNombre(NombreRol nombre);

    List<Rol> findByNombreIn(Collection<NombreRol> nombres);
}
