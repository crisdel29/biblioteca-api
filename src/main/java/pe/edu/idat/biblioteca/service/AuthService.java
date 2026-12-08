package pe.edu.idat.biblioteca.service;

import pe.edu.idat.biblioteca.dto.request.LoginRequest;
import pe.edu.idat.biblioteca.dto.request.RefreshRequest;
import pe.edu.idat.biblioteca.dto.request.RegistroRequest;
import pe.edu.idat.biblioteca.dto.response.AuthResponse;
import pe.edu.idat.biblioteca.dto.response.UsuarioResponse;

public interface AuthService
{
    AuthResponse login(LoginRequest request);

    AuthResponse refrescar(RefreshRequest request);

    UsuarioResponse registrar(RegistroRequest request);
}
