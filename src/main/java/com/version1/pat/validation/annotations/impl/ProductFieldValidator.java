package com.version1.pat.validation.annotations.impl;

import com.version1.pat.lookups.products.MatchedProduct;
import com.version1.pat.lookups.products.ProductsService;
import com.version1.pat.validation.annotations.ProductField;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;
import java.lang.reflect.Field;
import java.util.Optional;

@Slf4j
public class ProductFieldValidator implements ConstraintValidator<ProductField, Object> {

    @Autowired
    private ProductsService productsService;

    @Override
    public boolean isValid(final Object dto, final ConstraintValidatorContext context) {
        boolean valid = true;
        try {
            ProductField productField = dto.getClass().getDeclaredAnnotation(ProductField.class);

            Field nameField = dto.getClass().getDeclaredField(productField.name());
            Field verField = dto.getClass().getDeclaredField(productField.version());
            nameField.setAccessible(true);
            verField.setAccessible(true);

            String name = (String) nameField.get(dto);
            String version = (String) verField.get(dto);

            if (StringUtils.hasText(name)) {
                Optional<MatchedProduct> matchedProduct = productsService.fuzzySearch(productField.category(), name, version);
                if (matchedProduct.isEmpty() || (StringUtils.hasText(version) && matchedProduct.get().getVersion() == null)) {
                    valid = false;
                }
            }

        }
        catch (final Exception e)
        {
            log.error("Exception validating product " + e.getMessage(), e);
        }
        return valid;
    }

}
