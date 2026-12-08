package pe.edu.idat.biblioteca.security;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import pe.edu.idat.biblioteca.model.Usuario;
import pe.edu.idat.biblioteca.repository.UsuarioRepository;

/**
 * Puente entre la tabla usuario y Spring Security.
 * Cada rol de la relación N:M usuario_rol se convierte en una autoridad ROLE_ADMIN o ROLE_USUARIO.
 */
@Service
@RequiredArgsConstructor
public class UsuarioDetailsService implements UserDetailsService
{
    private final UsuarioRepository usuarioRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Usuario u = usuarioRepository.findByUsernameIgnoreCase(username)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));
        return User.withUsername(u.getUsername())
                .password(u.getPassword())
                .authorities(u.getRoles().stream()
                        .map(r -> new SimpleGrantedAuthority("ROLE_" + r.getNombre().name()))
                        .toList())
                .disabled(!u.isActivo())                // usuario desactivado = no puede entrar
                .build();
    }
}
