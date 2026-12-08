package pe.edu.idat.biblioteca.mapper;

import org.mapstruct.Mapper;
import pe.edu.idat.biblioteca.dto.response.CategoriaResponse;
import pe.edu.idat.biblioteca.model.Categoria;

import java.util.List;

@Mapper(componentModel = "spring")
public interface CategoriaMapper
{
    CategoriaResponse toResponse(Categoria categoria);

    List<CategoriaResponse> toResponseList(List<Categoria> categorias);
}
