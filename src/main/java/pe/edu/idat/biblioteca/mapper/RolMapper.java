package pe.edu.idat.biblioteca.mapper;

import org.mapstruct.Mapper;
import pe.edu.idat.biblioteca.dto.response.RolResponse;
import pe.edu.idat.biblioteca.model.Rol;

import java.util.List;

@Mapper(componentModel = "spring")
public interface RolMapper
{
    RolResponse toResponse(Rol rol);                    // el enum nombre pasa a String solo

    List<RolResponse> toResponseList(List<Rol> roles);
}
