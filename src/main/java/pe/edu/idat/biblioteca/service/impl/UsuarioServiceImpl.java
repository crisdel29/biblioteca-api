package pe.edu.idat.biblioteca.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.idat.biblioteca.dto.request.CambiarPasswordRequest;
import pe.edu.idat.biblioteca.dto.request.UsuarioCrearRequest;
import pe.edu.idat.biblioteca.dto.response.RolResponse;
import pe.edu.idat.biblioteca.dto.response.UsuarioResponse;
import pe.edu.idat.biblioteca.exception.ConflictoException;
import pe.edu.idat.biblioteca.exception.RecursoNoEncontradoException;
import pe.edu.idat.biblioteca.exception.ReglaNegocioException;
import pe.edu.idat.biblioteca.mapper.RolMapper;
import pe.edu.idat.biblioteca.mapper.UsuarioMapper;
import pe.edu.idat.biblioteca.model.NombreRol;
import pe.edu.idat.biblioteca.model.Rol;
import pe.edu.idat.biblioteca.model.Usuario;
import pe.edu.idat.biblioteca.repository.RolRepository;
import pe.edu.idat.biblioteca.repository.UsuarioRepository;
import pe.edu.idat.biblioteca.service.UsuarioService;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UsuarioServiceImpl implements UsuarioService
{
    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final UsuarioMapper usuarioMapper;
    private final RolMapper rolMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public UsuarioResponse crear(UsuarioCrearRequest r) {
        return usuarioMapper.toResponse(guardar(r.username(), r.password(), r.nombres(), r.apellidos(),
                r.correo(), r.codigoUniversitario(), r.roles()));
    }

    /**
     * Valida duplicados, cifra la contraseña y guarda. También lo usa AuthService.registrar()
     * (con rol USUARIO), por eso es público.
     */
    @Transactional
    public Usuario guardar(String username, String password, String nombres, String apellidos, String correo,
                           String codigo, Set<NombreRol> nombresRol) {
        if (usuarioRepository.existsByUsernameIgnoreCase(username.trim())) {
            throw new ConflictoException("Ya existe el usuario " + username);
        }
        if (usuarioRepository.existsByCorreoIgnoreCase(correo.trim())) {
            throw new ConflictoException("Ya existe un usuario con el correo " + correo);
        }
        if (usuarioRepository.existsByCodigoUniversitarioIgnoreCase(codigo.trim())) {
            throw new ConflictoException("Ya existe un usuario con el código universitario " + codigo);
        }
        return usuarioRepository.save(Usuario.builder()
                .username(username.trim())
                .password(passwordEncoder.encode(password))          // nunca en texto plano
                .nombres(nombres.trim())
                .apellidos(apellidos.trim())
                .correo(correo.trim().toLowerCase())
                .codigoUniversitario(codigo.trim().toUpperCase())
                .roles(resolverRoles(nombresRol))
                .activo(true)
                .fechaCreacion(LocalDateTime.now())
                .build());
    }

    @Override
    public List<UsuarioResponse> listar() {
        return usuarioMapper.toResponseList(usuarioRepository.findAllByOrderByApellidosAscNombresAsc());
    }

    @Override
    public UsuarioResponse buscar(Long id) {
        return usuarioMapper.toResponse(porId(id));
    }

    @Override
    @Transactional
    public UsuarioResponse cambiarRoles(Long id, Set<NombreRol> roles, String usernameActual) {
        Usuario u = porId(id);
        // evita que el administrador se quite a sí mismo el rol ADMIN y se quede sin acceso
        if (u.getUsername().equalsIgnoreCase(usernameActual) && !roles.contains(NombreRol.ADMIN)) {
            throw new ReglaNegocioException("No puedes quitarte tu propio rol ADMIN");
        }
        u.setRoles(resolverRoles(roles));          // Hibernate actualiza la tabla usuario_rol al confirmar
        return usuarioMapper.toResponse(u);
    }

    @Override
    @Transactional
    public UsuarioResponse cambiarEstado(Long id, boolean activo, String usernameActual) {
        Usuario u = porId(id);
        if (!activo && u.getUsername().equalsIgnoreCase(usernameActual)) {
            throw new ReglaNegocioException("No puedes desactivar tu propio usuario");
        }
        u.setActivo(activo);                       // dirty checking: no hace falta save()
        return usuarioMapper.toResponse(u);
    }

    @Override
    public UsuarioResponse perfil(String username) {
        return usuarioMapper.toResponse(porUsername(username));
    }

    @Override
    @Transactional
    public void cambiarPassword(String username, CambiarPasswordRequest r) {
        Usuario u = porUsername(username);
        if (!passwordEncoder.matches(r.actual(), u.getPassword())) {
            throw new ReglaNegocioException("La contraseña actual no es correcta");
        }
        if (r.actual().equals(r.nueva())) {
            throw new ReglaNegocioException("La contraseña nueva debe ser distinta de la actual");
        }
        u.setPassword(passwordEncoder.encode(r.nueva()));
    }

    @Override
    public List<RolResponse> roles() {
        return rolMapper.toResponseList(rolRepository.findAll());
    }

    private Set<Rol> resolverRoles(Set<NombreRol> nombres) {
        List<Rol> roles = rolRepository.findByNombreIn(nombres);
        if (roles.size() != nombres.size()) {
            throw new RecursoNoEncontradoException("Alguno de los roles no existe: " + nombres);
        }
        return new HashSet<>(roles);
    }

    private Usuario porId(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el usuario con id " + id));
    }

    private Usuario porUsername(String username) {
        return usuarioRepository.findByUsernameIgnoreCase(username)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el usuario " + username));
    }
}
