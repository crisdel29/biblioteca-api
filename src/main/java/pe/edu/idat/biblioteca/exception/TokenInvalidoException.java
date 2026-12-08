package pe.edu.idat.biblioteca.exception;

/** HTTP 401 - el refresh token no es válido, está vencido o su usuario ya no puede entrar. */
public class TokenInvalidoException extends RuntimeException
{
    public TokenInvalidoException(String mensaje) { super(mensaje); }
}
