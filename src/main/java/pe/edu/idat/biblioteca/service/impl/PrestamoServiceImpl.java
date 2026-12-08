package pe.edu.idat.biblioteca.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.idat.biblioteca.config.AppProperties;
import pe.edu.idat.biblioteca.dto.request.DevolucionRequest;
import pe.edu.idat.biblioteca.dto.request.PrestamoRequest;
import pe.edu.idat.biblioteca.dto.response.PrestamoResponse;
import pe.edu.idat.biblioteca.dto.response.ResumenUsuarioResponse;
import pe.edu.idat.biblioteca.exception.ConflictoException;
import pe.edu.idat.biblioteca.exception.RecursoNoEncontradoException;
import pe.edu.idat.biblioteca.exception.ReglaNegocioException;
import pe.edu.idat.biblioteca.mapper.PrestamoMapper;
import pe.edu.idat.biblioteca.model.EstadoPrestamo;
import pe.edu.idat.biblioteca.model.Libro;
import pe.edu.idat.biblioteca.model.Prestamo;
import pe.edu.idat.biblioteca.model.Usuario;
import pe.edu.idat.biblioteca.repository.LibroRepository;
import pe.edu.idat.biblioteca.repository.PrestamoRepository;
import pe.edu.idat.biblioteca.repository.UsuarioRepository;
import pe.edu.idat.biblioteca.service.PrestamoService;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * Reglas de negocio de préstamos y devoluciones. Cada método que escribe es una transacción:
 * si una regla falla, no se guarda nada (ni el préstamo ni el cambio de stock).
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PrestamoServiceImpl implements PrestamoService
{
    private final PrestamoRepository prestamoRepository;
    private final UsuarioRepository usuarioRepository;
    private final LibroRepository libroRepository;
    private final PrestamoMapper prestamoMapper;
    private final AppProperties props;

    @Override
    @Transactional
    public PrestamoResponse registrar(PrestamoRequest r, String usernameAdmin) {
        AppProperties.Prestamo reglas = props.prestamo();
        LocalDate hoy = LocalDate.now();

        Usuario usuario = usuarioRepository.findById(r.usuarioId())
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el usuario con id " + r.usuarioId()));
        Libro libro = libroRepository.findById(r.libroId())
                .filter(Libro::isActivo)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el libro con id " + r.libroId()));

        int dias = r.dias() == null ? reglas.diasPorDefecto() : r.dias();

        // 1. el usuario debe estar habilitado
        if (!usuario.isActivo()) {
            throw new ReglaNegocioException("El usuario " + usuario.getUsername() + " está desactivado");
        }
        // 2. plazo dentro del máximo permitido por la biblioteca
        if (dias > reglas.diasMaximos()) {
            throw new ReglaNegocioException("El plazo máximo de préstamo es de " + reglas.diasMaximos() + " días");
        }
        // 3. no puede tener préstamos vencidos sin devolver
        if (prestamoRepository.existsByUsuarioIdAndEstadoAndFechaVencimientoBefore(
                usuario.getId(), EstadoPrestamo.ACTIVO, hoy)) {
            throw new ReglaNegocioException("El usuario tiene préstamos vencidos: debe devolverlos primero");
        }
        // 4. límite de préstamos simultáneos
        if (prestamoRepository.countByUsuarioIdAndEstado(usuario.getId(), EstadoPrestamo.ACTIVO) >= reglas.maxActivos()) {
            throw new ReglaNegocioException("El usuario ya tiene " + reglas.maxActivos()
                    + " préstamos activos, que es el máximo permitido");
        }
        // 5. no dos ejemplares del mismo libro a la vez
        if (prestamoRepository.existsByUsuarioIdAndLibroIdAndEstado(usuario.getId(), libro.getId(), EstadoPrestamo.ACTIVO)) {
            throw new ConflictoException("El usuario ya tiene prestado un ejemplar de \"" + libro.getTitulo() + "\"");
        }
        // 6. debe quedar al menos un ejemplar en estantería
        if (libro.getEjemplaresDisponibles() <= 0) {
            throw new ReglaNegocioException("No hay ejemplares disponibles de \"" + libro.getTitulo() + "\"");
        }

        libro.setEjemplaresDisponibles(libro.getEjemplaresDisponibles() - 1);   // @Version protege la carrera

        Prestamo prestamo = Prestamo.builder()
                .usuario(usuario)
                .libro(libro)
                .registradoPor(usuarioRepository.findByUsernameIgnoreCase(usernameAdmin).orElse(null))
                .fechaPrestamo(hoy)
                .fechaVencimiento(hoy.plusDays(dias))
                .estado(EstadoPrestamo.ACTIVO)
                .diasRetraso(0)
                .multa(BigDecimal.ZERO.setScale(2))
                .observacion(limpiar(r.observacion()))
                .fechaRegistro(LocalDateTime.now())
                .build();
        return prestamoMapper.toResponse(prestamoRepository.save(prestamo));
    }

    @Override
    @Transactional
    public PrestamoResponse devolver(Long id, DevolucionRequest r) {
        Prestamo p = prestamoRepository.findDetalleById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el préstamo con id " + id));
        if (p.getEstado() == EstadoPrestamo.DEVUELTO) {
            throw new ReglaNegocioException("El préstamo " + id + " ya fue devuelto el " + p.getFechaDevolucion());
        }

        LocalDate hoy = LocalDate.now();
        int diasRetraso = (int) Math.max(0, ChronoUnit.DAYS.between(p.getFechaVencimiento(), hoy));
        BigDecimal multa = props.prestamo().multaPorDia()
                .multiply(BigDecimal.valueOf(diasRetraso))
                .setScale(2, RoundingMode.HALF_UP);

        p.setEstado(EstadoPrestamo.DEVUELTO);
        p.setFechaDevolucion(hoy);
        p.setDiasRetraso(diasRetraso);
        p.setMulta(multa);
        String obs = r == null ? null : limpiar(r.observacion());
        if (obs != null) {
            p.setObservacion(obs);
        }

        Libro libro = p.getLibro();
        libro.setEjemplaresDisponibles(libro.getEjemplaresDisponibles() + 1);  // el ejemplar vuelve a estantería

        return prestamoMapper.toResponse(p);        // dirty checking: los UPDATE se ejecutan al confirmar
    }

    @Override
    public PrestamoResponse buscar(Long id) {
        return prestamoMapper.toResponse(prestamoRepository.findDetalleById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el préstamo con id " + id)));
    }

    @Override
    public List<PrestamoResponse> listar(EstadoPrestamo estado) {
        List<Prestamo> prestamos = estado == null
                ? prestamoRepository.findAllByOrderByFechaPrestamoDescIdDesc()
                : prestamoRepository.findByEstadoOrderByFechaVencimientoAsc(estado);
        return prestamoMapper.toResponseList(prestamos);
    }

    @Override
    public List<PrestamoResponse> vencidos() {
        return prestamoMapper.toResponseList(prestamoRepository.vencidos(LocalDate.now()));
    }

    @Override
    public List<PrestamoResponse> historialDeUsuario(Long usuarioId) {
        if (!usuarioRepository.existsById(usuarioId)) {
            throw new RecursoNoEncontradoException("No existe el usuario con id " + usuarioId);
        }
        return prestamoMapper.toResponseList(prestamoRepository.findByUsuarioIdOrderByFechaPrestamoDescIdDesc(usuarioId));
    }

    @Override
    public List<PrestamoResponse> misPrestamos(String username, EstadoPrestamo estado) {
        List<Prestamo> prestamos = estado == null
                ? prestamoRepository.findByUsuarioUsernameIgnoreCaseOrderByFechaPrestamoDescIdDesc(username)
                : prestamoRepository.findByUsuarioUsernameIgnoreCaseAndEstadoOrderByFechaPrestamoDescIdDesc(username, estado);
        return prestamoMapper.toResponseList(prestamos);
    }

    @Override
    public ResumenUsuarioResponse miResumen(String username) {
        long activos = prestamoRepository.countByUsuarioUsernameIgnoreCaseAndEstado(username, EstadoPrestamo.ACTIVO);
        long vencidos = prestamoRepository.countByUsuarioUsernameIgnoreCaseAndEstadoAndFechaVencimientoBefore(
                username, EstadoPrestamo.ACTIVO, LocalDate.now());
        long disponibles = vencidos > 0 ? 0 : Math.max(0, props.prestamo().maxActivos() - activos);
        return new ResumenUsuarioResponse(username, activos, vencidos, disponibles);
    }

    private String limpiar(String texto) {
        return (texto == null || texto.isBlank()) ? null : texto.trim();
    }
}
