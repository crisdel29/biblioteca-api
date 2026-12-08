package pe.edu.idat.biblioteca.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.idat.biblioteca.dto.request.LibroRequest;
import pe.edu.idat.biblioteca.dto.response.LibroPopularResponse;
import pe.edu.idat.biblioteca.dto.response.LibroResponse;
import pe.edu.idat.biblioteca.dto.response.PaginaResponse;
import pe.edu.idat.biblioteca.exception.ConflictoException;
import pe.edu.idat.biblioteca.exception.RecursoNoEncontradoException;
import pe.edu.idat.biblioteca.exception.ReglaNegocioException;
import pe.edu.idat.biblioteca.mapper.LibroMapper;
import pe.edu.idat.biblioteca.model.Categoria;
import pe.edu.idat.biblioteca.model.EstadoPrestamo;
import pe.edu.idat.biblioteca.model.Libro;
import pe.edu.idat.biblioteca.repository.CategoriaRepository;
import pe.edu.idat.biblioteca.repository.LibroRepository;
import pe.edu.idat.biblioteca.repository.PrestamoRepository;
import pe.edu.idat.biblioteca.service.LibroService;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class LibroServiceImpl implements LibroService
{
    private final LibroRepository libroRepository;
    private final CategoriaRepository categoriaRepository;
    private final PrestamoRepository prestamoRepository;
    private final LibroMapper libroMapper;

    @Override
    @Transactional
    public LibroResponse crear(LibroRequest r) {
        if (libroRepository.existsByIsbn(r.isbn())) {
            throw new ConflictoException("Ya existe un libro con el ISBN " + r.isbn());
        }
        Libro libro = Libro.builder()
                .isbn(r.isbn())
                .titulo(r.titulo().trim())
                .autor(r.autor().trim())
                .editorial(r.editorial().trim())
                .anioPublicacion(r.anioPublicacion())
                .categoria(categoria(r.categoriaId()))
                .ejemplaresTotales(r.ejemplaresTotales())
                .ejemplaresDisponibles(r.ejemplaresTotales())    // al inicio todos están en estantería
                .activo(true)
                .build();
        return libroMapper.toResponse(libroRepository.save(libro));
    }

    @Override
    @Transactional
    public LibroResponse actualizar(Long id, LibroRequest r) {
        Libro libro = libroActivo(id);
        if (libroRepository.existsByIsbnAndIdNot(r.isbn(), id)) {
            throw new ConflictoException("Ya existe otro libro con el ISBN " + r.isbn());
        }
        // los ejemplares prestados no cambian al editar: solo cambia el total
        int prestados = libro.getEjemplaresTotales() - libro.getEjemplaresDisponibles();
        if (r.ejemplaresTotales() < prestados) {
            throw new ReglaNegocioException("No puedes dejar " + r.ejemplaresTotales()
                    + " ejemplares: hay " + prestados + " prestados en este momento");
        }
        libro.setIsbn(r.isbn());
        libro.setTitulo(r.titulo().trim());
        libro.setAutor(r.autor().trim());
        libro.setEditorial(r.editorial().trim());
        libro.setAnioPublicacion(r.anioPublicacion());
        libro.setCategoria(categoria(r.categoriaId()));
        libro.setEjemplaresTotales(r.ejemplaresTotales());
        libro.setEjemplaresDisponibles(r.ejemplaresTotales() - prestados);
        return libroMapper.toResponse(libro);               // dirty checking: UPDATE al confirmar
    }

    @Override
    @Transactional
    public void darDeBaja(Long id) {
        Libro libro = libroActivo(id);
        if (prestamoRepository.countByLibroIdAndEstado(id, EstadoPrestamo.ACTIVO) > 0) {
            throw new ReglaNegocioException("No se puede dar de baja: el libro tiene préstamos sin devolver");
        }
        libro.setActivo(false);              // baja lógica: el historial de préstamos se conserva
    }

    @Override
    public LibroResponse buscar(Long id) {
        return libroMapper.toResponse(libroActivo(id));
    }

    @Override
    public PaginaResponse<LibroResponse> catalogo(String texto, Long categoriaId, boolean soloDisponibles,
                                                  Pageable pageable) {
        String patron = (texto == null || texto.isBlank()) ? "%" : "%" + texto.trim().toLowerCase() + "%";
        long categoria = categoriaId == null ? 0L : categoriaId;
        return PaginaResponse.de(libroRepository.buscar(patron, categoria, soloDisponibles, pageable),
                libroMapper::toResponse);
    }

    @Override
    public List<LibroPopularResponse> masPrestados(int top) {
        return prestamoRepository.librosMasPrestados(PageRequest.of(0, top));
    }

    private Libro libroActivo(Long id) {
        return libroRepository.findWithCategoriaById(id)
                .filter(Libro::isActivo)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el libro con id " + id));
    }

    private Categoria categoria(Long id) {
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe la categoría con id " + id));
    }
}
