package pe.edu.idat.biblioteca.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

/**
 * Validación personalizada a nivel de clase (compara dos campos del mismo DTO):
 * el título y el autor de un libro no pueden ser iguales, un error típico al llenar el formulario.
 */
@Documented
@Constraint(validatedBy = TituloDistintoDeAutorValidator.class)
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface TituloDistintoDeAutor
{
    String message() default "El título y el autor no pueden ser iguales";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
