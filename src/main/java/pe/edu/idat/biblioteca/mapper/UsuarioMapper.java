package pe.edu.idat.biblioteca.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import pe.edu.idat.biblioteca.dto.response.UsuarioResponse;
import pe.edu.idat.biblioteca.model.Usuario;

import java.util.List;

/** MapStruct genera la implementación al compilar. El DTO no tiene campo password: nunca se filtra. */
@Mapper(componentModel = "spring")
public interface UsuarioMapper
{
    @Mapping(source = "fechaCreacion", target = "creadoEn")
    @Mapping(target = "roles", expression = "java(nombresDeRoles(usuario))")
    UsuarioResponse toResponse(Usuario usuario);

    List<UsuarioResponse> toResponseList(List<Usuario> usuarios);

    /** Set<Rol> (N:M) -> ["ADMIN", "USUARIO"], ordenado. */
    default List<String> nombresDeRoles(Usuario usuario) {
        return usuario.getRoles().stream().map(r -> r.getNombre().name()).sorted().toList();
    }
}
