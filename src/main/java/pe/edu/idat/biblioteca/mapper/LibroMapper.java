package pe.edu.idat.biblioteca.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import pe.edu.idat.biblioteca.dto.response.LibroResponse;
import pe.edu.idat.biblioteca.model.Libro;

import java.util.List;

@Mapper(componentModel = "spring")
public interface LibroMapper
{
    @Mapping(source = "categoria.nombre", target = "categoria")
    @Mapping(target = "disponible", expression = "java(libro.getEjemplaresDisponibles() != null && libro.getEjemplaresDisponibles() > 0)")
    LibroResponse toResponse(Libro libro);

    List<LibroResponse> toResponseList(List<Libro> libros);
}
