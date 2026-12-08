package pe.edu.idat.biblioteca.service;

import pe.edu.idat.biblioteca.dto.request.CambiarPasswordRequest;
import pe.edu.idat.biblioteca.dto.request.UsuarioCrearRequest;
import pe.edu.idat.biblioteca.dto.response.RolResponse;
import pe.edu.idat.biblioteca.dto.response.UsuarioResponse;
import pe.edu.idat.biblioteca.model.NombreRol;

import java.util.List;
import java.util.Set;

public interface UsuarioService
{
    UsuarioResponse crear(UsuarioCrearRequest request);

    List<UsuarioResponse> listar();

    UsuarioResponse buscar(Long id);

    UsuarioResponse cambiarRoles(Long id, Set<NombreRol> roles, String usernameActual);

    UsuarioResponse cambiarEstado(Long id, boolean activo, String usernameActual);

    UsuarioResponse perfil(String username);

    void cambiarPassword(String username, CambiarPasswordRequest request);

    List<RolResponse> roles();
}
