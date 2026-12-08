package pe.edu.idat.biblioteca.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.idat.biblioteca.model.Categoria;
import pe.edu.idat.biblioteca.model.Libro;
import pe.edu.idat.biblioteca.model.NombreRol;
import pe.edu.idat.biblioteca.model.Rol;
import pe.edu.idat.biblioteca.model.Usuario;
import pe.edu.idat.biblioteca.repository.CategoriaRepository;
import pe.edu.idat.biblioteca.repository.LibroRepository;
import pe.edu.idat.biblioteca.repository.RolRepository;
import pe.edu.idat.biblioteca.repository.UsuarioRepository;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Datos iniciales al arrancar (solo crea lo que falta, se puede reiniciar sin duplicar):
 *  1) los roles ADMIN y USUARIO;
 *  2) el primer bibliotecario ADMIN (datos en app.admin.*), con su contraseña cifrada en BCrypt;
 *  3) si app.cargar-datos-demo=true y no hay libros, un catálogo de ejemplo.
 * Sin el ADMIN inicial nadie podría registrar libros ni préstamos: el registro público siempre da rol USUARIO.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements ApplicationRunner
{
    private final RolRepository rolRepository;
    private final UsuarioRepository usuarioRepository;
    private final CategoriaRepository categoriaRepository;
    private final LibroRepository libroRepository;
    private final PasswordEncoder passwordEncoder;
    private final AppProperties props;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        Rol admin = crearRolSiFalta(NombreRol.ADMIN, "Bibliotecario: gestiona libros, usuarios, préstamos y devoluciones");
        crearRolSiFalta(NombreRol.USUARIO, "Estudiante o docente: consulta el catálogo y su historial");
        crearAdminSiFalta(admin);
        if (props.cargarDatosDemo() && libroRepository.count() == 0) {
            cargarCatalogoDemo();
        }
    }

    private Rol crearRolSiFalta(NombreRol nombre, String descripcion) {
        return rolRepository.findByNombre(nombre)
                .orElseGet(() -> rolRepository.save(Rol.builder().nombre(nombre).descripcion(descripcion).build()));
    }

    private void crearAdminSiFalta(Rol rolAdmin) {
        AppProperties.Admin a = props.admin();
        if (a == null || a.username() == null || a.username().isBlank()
                || usuarioRepository.existsByUsernameIgnoreCase(a.username())) {
            return;
        }
        usuarioRepository.save(Usuario.builder()
                .username(a.username())
                .password(passwordEncoder.encode(a.password()))
                .nombres("Administrador")
                .apellidos("Biblioteca")
                .correo(a.correo().toLowerCase())
                .codigoUniversitario("A000000")
                .roles(new HashSet<>(Set.of(rolAdmin)))
                .activo(true)
                .fechaCreacion(LocalDateTime.now())
                .build());
        log.info("Usuario ADMIN inicial creado: {}", a.username());
    }

    private void cargarCatalogoDemo() {
        Categoria prog = categoria("Programación");
        Categoria bd = categoria("Base de datos");
        Categoria ing = categoria("Ingeniería de software");
        Categoria mat = categoria("Matemática");

        List<Libro> libros = List.of(
                libro("9780132350884", "Clean Code", "Robert C. Martin", "Prentice Hall", 2008, ing, 3),
                libro("9780134685991", "Effective Java", "Joshua Bloch", "Addison-Wesley", 2018, prog, 2),
                libro("9781617294945", "Spring in Action", "Craig Walls", "Manning", 2018, prog, 2),
                libro("9780201633610", "Design Patterns", "Erich Gamma", "Addison-Wesley", 1994, ing, 1),
                libro("9780073523323", "Database System Concepts", "Abraham Silberschatz", "McGraw-Hill", 2019, bd, 2),
                libro("9780321573513", "Algorithms", "Robert Sedgewick", "Addison-Wesley", 2011, prog, 2),
                libro("9780470458365", "Cálculo", "James Stewart", "Cengage", 2012, mat, 4));
        libroRepository.saveAll(libros);
        log.info("Catálogo de ejemplo cargado: {} libros", libros.size());
    }

    private Categoria categoria(String nombre) {
        return categoriaRepository.findAllByOrderByNombreAsc().stream()
                .filter(c -> c.getNombre().equalsIgnoreCase(nombre))
                .findFirst()
                .orElseGet(() -> categoriaRepository.save(Categoria.builder().nombre(nombre).build()));
    }

    private Libro libro(String isbn, String titulo, String autor, String editorial, int anio,
                        Categoria categoria, int ejemplares) {
        return Libro.builder().isbn(isbn).titulo(titulo).autor(autor).editorial(editorial)
                .anioPublicacion(anio).categoria(categoria)
                .ejemplaresTotales(ejemplares).ejemplaresDisponibles(ejemplares)
                .activo(true).build();
    }
}
