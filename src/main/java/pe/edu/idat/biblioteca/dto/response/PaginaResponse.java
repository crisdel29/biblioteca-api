package pe.edu.idat.biblioteca.dto.response;

import org.springframework.data.domain.Page;

import java.util.List;
import java.util.function.Function;

/** Página de resultados con un formato JSON estable (no se expone el objeto Page de Spring). */
public record PaginaResponse<T>(List<T> contenido, int pagina, int tamanio, long totalElementos,
                                int totalPaginas, boolean ultima) {

    public static <E, T> PaginaResponse<T> de(Page<E> page, Function<E, T> conversor) {
        return new PaginaResponse<>(page.getContent().stream().map(conversor).toList(),
                page.getNumber(), page.getSize(), page.getTotalElements(), page.getTotalPages(), page.isLast());
    }
}
