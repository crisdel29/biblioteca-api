package pe.edu.idat.biblioteca.dto.response;

import java.util.List;

/**
 * Respuesta del login y del refresh.
 * token: va en la cabecera "Authorization: Bearer token" (vida corta).
 * refreshToken: solo sirve para pedir tokens nuevos en POST /api/auth/refresh (vida larga).
 */
public record AuthResponse(String token, String refreshToken, String tipo, long expiraEnSegundos,
                           String username, List<String> roles) {
}
