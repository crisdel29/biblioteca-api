package pe.edu.idat.biblioteca.exception;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;

/**
 * Manejo centralizado de errores: convierte cada excepción en una respuesta JSON con formato
 * ProblemDetail (RFC 9457): type, title, status, detail, instance y, en validaciones, "errores".
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler
{
    // ---------------- errores de negocio ----------------

    @ExceptionHandler(RecursoNoEncontradoException.class)
    public ProblemDetail noEncontrado(RecursoNoEncontradoException ex, HttpServletRequest req) {
        return problema(HttpStatus.NOT_FOUND, "Recurso no encontrado", ex.getMessage(), req);
    }

    @ExceptionHandler(ConflictoException.class)
    public ProblemDetail conflicto(ConflictoException ex, HttpServletRequest req) {
        return problema(HttpStatus.CONFLICT, "Conflicto", ex.getMessage(), req);
    }

    @ExceptionHandler(ReglaNegocioException.class)
    public ProblemDetail regla(ReglaNegocioException ex, HttpServletRequest req) {
        return problema(HttpStatus.UNPROCESSABLE_ENTITY, "Regla de negocio incumplida", ex.getMessage(), req);
    }

    // ---------------- seguridad ----------------

    /** Login fallido: credenciales incorrectas o usuario desactivado (no se revela cuál de las dos). */
    @ExceptionHandler(AuthenticationException.class)
    public ProblemDetail autenticacion(AuthenticationException ex, HttpServletRequest req) {
        return problema(HttpStatus.UNAUTHORIZED, "No autenticado", "Usuario o contraseña incorrectos", req);
    }

    @ExceptionHandler(TokenInvalidoException.class)
    public ProblemDetail tokenInvalido(TokenInvalidoException ex, HttpServletRequest req) {
        return problema(HttpStatus.UNAUTHORIZED, "No autenticado", ex.getMessage(), req);
    }

    /** @PreAuthorize / @Secured rechazaron la llamada: autenticado pero sin el rol necesario. */
    @ExceptionHandler(AccessDeniedException.class)
    public ProblemDetail accesoDenegado(AccessDeniedException ex, HttpServletRequest req) {
        return problema(HttpStatus.FORBIDDEN, "Acceso denegado", "Tu rol no tiene permiso para esta operación", req);
    }

    // ---------------- validación y formato ----------------

    /** @Valid sobre un @RequestBody: lista cada campo con su mensaje. */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail validacion(MethodArgumentNotValidException ex, HttpServletRequest req) {
        List<String> errores = new ArrayList<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(e -> errores.add(e.getField() + ": " + e.getDefaultMessage()));
        ex.getBindingResult().getGlobalErrors()                 // validaciones a nivel de clase
                .forEach(e -> errores.add(e.getDefaultMessage()));
        errores.sort(String::compareTo);
        ProblemDetail p = problema(HttpStatus.BAD_REQUEST, "Solicitud inválida", "Hay datos incorrectos", req);
        p.setProperty("errores", errores);
        return p;
    }

    /** Validaciones sobre parámetros (@RequestParam, @PathVariable) con @Min, @Max... */
    @ExceptionHandler(HandlerMethodValidationException.class)
    public ProblemDetail validacionParametros(HandlerMethodValidationException ex, HttpServletRequest req) {
        List<String> errores = ex.getAllErrors().stream()
                .map(e -> e.getDefaultMessage()).sorted().toList();
        ProblemDetail p = problema(HttpStatus.BAD_REQUEST, "Solicitud inválida", "Hay parámetros incorrectos", req);
        p.setProperty("errores", errores);
        return p;
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ProblemDetail restriccion(ConstraintViolationException ex, HttpServletRequest req) {
        List<String> errores = ex.getConstraintViolations().stream()
                .map(v -> v.getMessage()).sorted().toList();
        ProblemDetail p = problema(HttpStatus.BAD_REQUEST, "Solicitud inválida", "Hay datos incorrectos", req);
        p.setProperty("errores", errores);
        return p;
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class,
            MissingServletRequestParameterException.class})
    public ProblemDetail formato(Exception ex, HttpServletRequest req) {
        return problema(HttpStatus.BAD_REQUEST, "Formato inválido",
                "Revisa el JSON, los valores permitidos (por ejemplo ADMIN o USUARIO) o el tipo de los parámetros", req);
    }

    // ---------------- base de datos ----------------

    /** Red de seguridad: la base rechazó el dato (unique, foreign key, not null). */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail integridad(DataIntegrityViolationException ex, HttpServletRequest req) {
        log.warn("Violación de integridad: {}", ex.getMostSpecificCause().getMessage());
        return problema(HttpStatus.CONFLICT, "Conflicto de datos",
                "La operación viola una restricción de la base de datos (dato duplicado o relacionado)", req);
    }

    /** @Version de Libro: otro usuario modificó el mismo libro al mismo tiempo (por ejemplo, el último ejemplar). */
    @ExceptionHandler(OptimisticLockingFailureException.class)
    public ProblemDetail concurrencia(OptimisticLockingFailureException ex, HttpServletRequest req) {
        return problema(HttpStatus.CONFLICT, "Conflicto de concurrencia",
                "Otro usuario modificó el registro al mismo tiempo. Vuelve a intentarlo", req);
    }

    // ---------------- cualquier otro error ----------------

    /**
     * Errores propios de Spring MVC (404 de ruta, 405 método, 415 tipo de contenido...) conservan su código;
     * cualquier otro error inesperado responde 500 sin mostrar detalles internos.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ProblemDetail> inesperado(Exception ex, HttpServletRequest req) {
        if (ex instanceof ErrorResponse er) {
            ProblemDetail body = er.getBody();
            body.setInstance(URI.create(req.getRequestURI()));
            return ResponseEntity.status(er.getStatusCode()).body(body);
        }
        log.error("Error no controlado en {}", req.getRequestURI(), ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(problema(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno",
                        "Ocurrió un error inesperado. Intenta nuevamente", req));
    }

    private ProblemDetail problema(HttpStatus estado, String titulo, String detalle, HttpServletRequest req) {
        ProblemDetail p = ProblemDetail.forStatusAndDetail(estado, detalle);
        p.setTitle(titulo);
        p.setInstance(URI.create(req.getRequestURI()));
        return p;
    }
}
