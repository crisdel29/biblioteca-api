package pe.edu.idat.biblioteca.service;

import org.springframework.data.domain.Pageable;
import pe.edu.idat.biblioteca.dto.request.LibroRequest;
import pe.edu.idat.biblioteca.dto.response.LibroPopularResponse;
import pe.edu.idat.biblioteca.dto.response.LibroResponse;
import pe.edu.idat.biblioteca.dto.response.PaginaResponse;

import java.util.List;

public interface LibroService
{
    LibroResponse crear(LibroRequest request);

    LibroResponse actualizar(Long id, LibroRequest request);

    void darDeBaja(Long id);

    LibroResponse buscar(Long id);

    /** Catálogo paginado. texto busca en título, autor o ISBN; los filtros son opcionales. */
    PaginaResponse<LibroResponse> catalogo(String texto, Long categoriaId, boolean soloDisponibles, Pageable pageable);

    List<LibroPopularResponse> masPrestados(int top);
}
