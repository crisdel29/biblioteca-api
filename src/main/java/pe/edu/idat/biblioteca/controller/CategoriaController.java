package pe.edu.idat.biblioteca.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import pe.edu.idat.biblioteca.dto.request.CategoriaRequest;
import pe.edu.idat.biblioteca.dto.response.CategoriaResponse;
import pe.edu.idat.biblioteca.service.CategoriaService;

import java.util.List;

@Tag(name = "2. Categorías")
@RestController
@RequestMapping("/api/categorias")
@RequiredArgsConstructor
public class CategoriaController
{
    private final CategoriaService categoriaService;

    @Operation(summary = "Listar categorías (ADMIN y USUARIO)")
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','USUARIO')")
    public List<CategoriaResponse> listar() {
        return categoriaService.listar();
    }

    @Operation(summary = "Crear categoría (solo ADMIN)")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public CategoriaResponse crear(@Valid @RequestBody CategoriaRequest request) {
        return categoriaService.crear(request);
    }
}
