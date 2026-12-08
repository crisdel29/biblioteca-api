package pe.edu.idat.biblioteca.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import pe.edu.idat.biblioteca.config.AppProperties;
import pe.edu.idat.biblioteca.dto.request.PrestamoRequest;
import pe.edu.idat.biblioteca.dto.response.PrestamoResponse;
import pe.edu.idat.biblioteca.exception.ConflictoException;
import pe.edu.idat.biblioteca.exception.RecursoNoEncontradoException;
import pe.edu.idat.biblioteca.exception.ReglaNegocioException;
import pe.edu.idat.biblioteca.mapper.PrestamoMapper;
import pe.edu.idat.biblioteca.model.*;
import pe.edu.idat.biblioteca.repository.LibroRepository;
import pe.edu.idat.biblioteca.repository.PrestamoRepository;
import pe.edu.idat.biblioteca.repository.UsuarioRepository;
import pe.edu.idat.biblioteca.service.impl.PrestamoServiceImpl;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Pruebas unitarias de las reglas de préstamo y devolución (sin base de datos: los repositorios son mocks).
 * Ejecutar con: mvnw test
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class PrestamoServiceImplTest
{
    @Mock PrestamoRepository prestamoRepository;
    @Mock UsuarioRepository usuarioRepository;
    @Mock LibroRepository libroRepository;

    private PrestamoServiceImpl service;
    private Usuario usuario;
    private Libro libro;

    @BeforeEach
    void preparar() {
        AppProperties props = new AppProperties(null, null, null,
                new AppProperties.Prestamo(7, 15, 3, new BigDecimal("0.50")), false);
        service = new PrestamoServiceImpl(prestamoRepository, usuarioRepository, libroRepository,
                new PrestamoMapper(), props);

        usuario = Usuario.builder().id(10L).username("ana").nombres("Ana").apellidos("Torres")
                .activo(true).fechaCreacion(LocalDateTime.now()).build();
        libro = Libro.builder().id(20L).isbn("9780132350884").titulo("Clean Code").autor("Robert C. Martin")
                .editorial("Prentice Hall").anioPublicacion(2008).ejemplaresTotales(2).ejemplaresDisponibles(2)
                .activo(true).build();

        when(usuarioRepository.findById(10L)).thenReturn(Optional.of(usuario));
        when(libroRepository.findById(20L)).thenReturn(Optional.of(libro));
        when(usuarioRepository.findByUsernameIgnoreCase("admin")).thenReturn(Optional.empty());
        when(prestamoRepository.save(any(Prestamo.class))).thenAnswer(inv -> {
            Prestamo p = inv.getArgument(0);
            p.setId(100L);
            return p;
        });
    }

    @Test
    @DisplayName("Registra el préstamo, descuenta un ejemplar y calcula el vencimiento")
    void registraPrestamo() {
        PrestamoResponse r = service.registrar(new PrestamoRequest(10L, 20L, 10, null), "admin");

        assertThat(r.estado()).isEqualTo("ACTIVO");
        assertThat(r.fechaVencimiento()).isEqualTo(LocalDate.now().plusDays(10));
        assertThat(libro.getEjemplaresDisponibles()).isEqualTo(1);
    }

    @Test
    @DisplayName("Usa el plazo por defecto cuando no se envían días")
    void plazoPorDefecto() {
        PrestamoResponse r = service.registrar(new PrestamoRequest(10L, 20L, null, null), "admin");
        assertThat(r.fechaVencimiento()).isEqualTo(LocalDate.now().plusDays(7));
    }

    @Test
    @DisplayName("Rechaza el préstamo si no hay ejemplares disponibles")
    void sinEjemplares() {
        libro.setEjemplaresDisponibles(0);
        assertThatThrownBy(() -> service.registrar(new PrestamoRequest(10L, 20L, 7, null), "admin"))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("No hay ejemplares");
        verify(prestamoRepository, never()).save(any());
    }

    @Test
    @DisplayName("Rechaza el préstamo si el usuario tiene préstamos vencidos")
    void conVencidos() {
        when(prestamoRepository.existsByUsuarioIdAndEstadoAndFechaVencimientoBefore(
                eq(10L), eq(EstadoPrestamo.ACTIVO), any(LocalDate.class))).thenReturn(true);
        assertThatThrownBy(() -> service.registrar(new PrestamoRequest(10L, 20L, 7, null), "admin"))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("vencidos");
    }

    @Test
    @DisplayName("Rechaza el préstamo si el usuario ya llegó al máximo de préstamos activos")
    void maximoActivos() {
        when(prestamoRepository.countByUsuarioIdAndEstado(10L, EstadoPrestamo.ACTIVO)).thenReturn(3L);
        assertThatThrownBy(() -> service.registrar(new PrestamoRequest(10L, 20L, 7, null), "admin"))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("máximo");
    }

    @Test
    @DisplayName("Rechaza un segundo ejemplar del mismo libro para el mismo usuario")
    void mismoLibro() {
        when(prestamoRepository.existsByUsuarioIdAndLibroIdAndEstado(10L, 20L, EstadoPrestamo.ACTIVO)).thenReturn(true);
        assertThatThrownBy(() -> service.registrar(new PrestamoRequest(10L, 20L, 7, null), "admin"))
                .isInstanceOf(ConflictoException.class);
    }

    @Test
    @DisplayName("Rechaza un plazo mayor al máximo configurado")
    void plazoExcedido() {
        assertThatThrownBy(() -> service.registrar(new PrestamoRequest(10L, 20L, 20, null), "admin"))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("15");
    }

    @Test
    @DisplayName("Responde 404 si el libro no existe")
    void libroInexistente() {
        when(libroRepository.findById(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.registrar(new PrestamoRequest(10L, 99L, 7, null), "admin"))
                .isInstanceOf(RecursoNoEncontradoException.class);
    }

    @Test
    @DisplayName("La devolución con 4 días de retraso genera multa de S/ 2.00 y libera el ejemplar")
    void devolucionConRetraso() {
        libro.setEjemplaresDisponibles(1);
        Prestamo p = Prestamo.builder().id(100L).usuario(usuario).libro(libro)
                .fechaPrestamo(LocalDate.now().minusDays(11))
                .fechaVencimiento(LocalDate.now().minusDays(4))
                .estado(EstadoPrestamo.ACTIVO).build();
        when(prestamoRepository.findDetalleById(100L)).thenReturn(Optional.of(p));

        PrestamoResponse r = service.devolver(100L, null);

        assertThat(r.estado()).isEqualTo("DEVUELTO");
        assertThat(r.diasRetraso()).isEqualTo(4);
        assertThat(r.multa()).isEqualByComparingTo("2.00");
        assertThat(libro.getEjemplaresDisponibles()).isEqualTo(2);
    }

    @Test
    @DisplayName("No permite devolver dos veces el mismo préstamo")
    void devolverDosVeces() {
        Prestamo p = Prestamo.builder().id(100L).usuario(usuario).libro(libro)
                .fechaPrestamo(LocalDate.now().minusDays(3)).fechaVencimiento(LocalDate.now().plusDays(4))
                .fechaDevolucion(LocalDate.now()).estado(EstadoPrestamo.DEVUELTO).build();
        when(prestamoRepository.findDetalleById(100L)).thenReturn(Optional.of(p));
        assertThatThrownBy(() -> service.devolver(100L, null)).isInstanceOf(ReglaNegocioException.class);
    }

    @Test
    @DisplayName("El historial del usuario marca como vencido un préstamo activo pasado de fecha")
    void historialMarcaVencidos() {
        Prestamo p = Prestamo.builder().id(5L).usuario(usuario).libro(libro)
                .fechaPrestamo(LocalDate.now().minusDays(10)).fechaVencimiento(LocalDate.now().minusDays(2))
                .estado(EstadoPrestamo.ACTIVO).build();
        when(prestamoRepository.findByUsuarioUsernameIgnoreCaseOrderByFechaPrestamoDescIdDesc(anyString()))
                .thenReturn(List.of(p));

        List<PrestamoResponse> r = service.misPrestamos("ana", null);

        assertThat(r).hasSize(1);
        assertThat(r.get(0).vencido()).isTrue();
        assertThat(r.get(0).diasRetraso()).isEqualTo(2);
    }
}
