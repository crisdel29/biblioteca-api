package pe.edu.idat.biblioteca.exception;

/** HTTP 422 - los datos son válidos pero la operación no está permitida por una regla de la biblioteca. */
public class ReglaNegocioException extends RuntimeException
{
    public ReglaNegocioException(String mensaje) { super(mensaje); }
}
