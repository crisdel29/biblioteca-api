package pe.edu.idat.biblioteca.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import pe.edu.idat.biblioteca.dto.request.LibroRequest;

public class TituloDistintoDeAutorValidator implements ConstraintValidator<TituloDistintoDeAutor, LibroRequest>
{
    @Override
    public boolean isValid(LibroRequest r, ConstraintValidatorContext context) {
        if (r == null || r.titulo() == null || r.autor() == null) {
            return true;                        // los campos vacíos ya los reporta @NotBlank
        }
        return !r.titulo().trim().equalsIgnoreCase(r.autor().trim());
    }
}
