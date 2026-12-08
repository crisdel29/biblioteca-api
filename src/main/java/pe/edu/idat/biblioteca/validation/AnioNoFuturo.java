package pe.edu.idat.biblioteca.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

/**
 * Validación personalizada: el año no puede ser posterior al año actual.
 * (Un @Max fijo quedaría desactualizado cada año.)
 */
@Documented
@Constraint(validatedBy = AnioNoFuturoValidator.class)
@Target({ElementType.FIELD, ElementType.RECORD_COMPONENT, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface AnioNoFuturo
{
    String message() default "El año de publicación no puede ser posterior al año actual";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
