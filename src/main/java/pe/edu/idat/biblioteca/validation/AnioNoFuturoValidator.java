package pe.edu.idat.biblioteca.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.time.Year;

public class AnioNoFuturoValidator implements ConstraintValidator<AnioNoFuturo, Integer>
{
    @Override
    public boolean isValid(Integer anio, ConstraintValidatorContext context) {
        // null lo valida @NotNull; aquí solo se revisa el rango superior
        return anio == null || anio <= Year.now().getValue();
    }
}
