package pe.edu.idat.biblioteca.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import pe.edu.idat.biblioteca.dto.request.LibroRequest;
import pe.edu.idat.biblioteca.dto.response.LibroPopularResponse;
import pe.edu.idat.biblioteca.dto.response.LibroResponse;
import pe.edu.idat.biblioteca.dto.response.PaginaResponse;
import pe.edu.idat.biblioteca.service.LibroService;

import java.util.List;

/**
 * Catálogo de libros.
 * Consultar: ADMIN y USUARIO. Agregar, editar y dar de baja: solo ADMIN (rúbrica: "Solo ADMIN puede agregar libros").
 */
@Tag(name = "3. Libros", description = "Catálogo de la biblioteca")
@RestController
@RequestMapping("/api/libros")
@RequiredArgsConstructor
public class LibroController
{
    private final LibroService libroService;

    @Operation(summary = "Consultar el catálogo (paginado)",
            description = "Filtros opcionales: texto (título, autor o ISBN), categoriaId y soloDisponibles. "
                    + "Paginación: page, size, sort (ej. sort=titulo,asc)")
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','USUARIO')")
    public PaginaResponse<LibroResponse> catalogo(
            @RequestParam(required = false) String texto,
            @RequestParam(required = false) Long categoriaId,
            @RequestParam(defaultValue = "false") boolean soloDisponibles,
            @ParameterObject @PageableDefault(size = 10, sort = "titulo", direction = Sort.Direction.ASC) Pageable pageable) {
        return libroService.catalogo(texto, categoriaId, soloDisponibles, pageable);
    }

    @Operation(summary = "Ver un libro")
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','USUARIO')")
    public LibroResponse buscar(@PathVariable Long id) {
        return libroService.buscar(id);
    }

    @Operation(summary = "Libros más prestados (solo ADMIN)")
    @GetMapping("/mas-prestados")
    @PreAuthorize("hasRole('ADMIN')")
    public List<LibroPopularResponse> masPrestados(
            @RequestParam(defaultValue = "5") @Min(value = 1, message = "top debe ser al menos 1")
            @Max(value = 20, message = "top no puede ser mayor que 20") int top) {
        return libroService.masPrestados(top);
    }

    @Operation(summary = "Agregar libro (solo ADMIN)")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public LibroResponse crear(@Valid @RequestBody LibroRequest request) {
        return libroService.crear(request);
    }

    @Operation(summary = "Editar libro (solo ADMIN)")
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public LibroResponse actualizar(@PathVariable Long id, @Valid @RequestBody LibroRequest request) {
        return libroService.actualizar(id, request);
    }

    @Operation(summary = "Dar de baja un libro (solo ADMIN)", description = "Baja lógica: no se permite si tiene préstamos activos")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void darDeBaja(@PathVariable Long id) {
        libroService.darDeBaja(id);
    }
}
