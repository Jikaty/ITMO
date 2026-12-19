package ru.itmo.lab3.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.Set;

public class AllowedRValidator implements ConstraintValidator<AllowedR, Double> {

    private static final Set<Double> ALLOWED = Set.of(1.0, 1.5, 2.0, 2.5, 3.0);

    @Override
    public boolean isValid(Double value, ConstraintValidatorContext context) {
        return value != null && ALLOWED.contains(value);
    }
}
