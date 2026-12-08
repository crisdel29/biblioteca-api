package pe.edu.idat.biblioteca.exception;

/** HTTP 409 - el dato ya existe o choca con otro. */
public class ConflictoException extends RuntimeException
{
    public ConflictoException(String mensaje) { super(mensaje); }
}
