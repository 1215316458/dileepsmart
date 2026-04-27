package com.ecommerce.productservice.validation;

import com.ecommerce.productservice.enums.Category;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

public class CategoryValidator implements ConstraintValidator<ValidCategory, String> {

    private Set<String> validCategories;

    @Override
    public void initialize(ValidCategory constraintAnnotation) {
        validCategories = Arrays.stream(Category.values())
                .map(Enum::name)
                .collect(Collectors.toSet());
    }

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null) return true; // let @NotNull handle null check
        return validCategories.contains(value.toUpperCase());
    }
}
