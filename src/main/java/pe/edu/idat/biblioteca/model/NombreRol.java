package pe.edu.idat.biblioteca.model;

/**
 * Nombres de rol permitidos. Spring Security los usa con el prefijo ROLE_ (ROLE_ADMIN, ROLE_USUARIO).
 */
public enum NombreRol
{
    ADMIN,      // bibliotecario: gestiona libros, usuarios, préstamos y devoluciones
    USUARIO     // estudiante o docente: consulta el catálogo y su historial de préstamos
}
