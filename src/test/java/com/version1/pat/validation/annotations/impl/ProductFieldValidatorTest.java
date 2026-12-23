package com.version1.pat.validation.annotations.impl;

import com.version1.pat.customer.portfolio.component.ComponentDto;
import com.version1.pat.lookups.products.MatchedProduct;
import com.version1.pat.lookups.products.Product;
import com.version1.pat.lookups.products.ProductsService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ProductFieldValidatorTest {

    @Mock
    private ProductsService service;

    @InjectMocks
    private ProductFieldValidator validator;

    @Test
    public void testDatabaseValidation_NotMatched() {
        ComponentDto dto = new ComponentDto();
        dto.setComponentTechnology("Invalid DB name");
        dto.setVersion("12.1");

        when(service.fuzzySearch(any(), any(), any())).thenReturn(Optional.empty());

        boolean valid = validator.isValid(dto, null);

        assertFalse(valid);
    }

    @Test
    public void testDatabaseValidation_Matched() {
        ComponentDto dto = new ComponentDto();
        dto.setComponentTechnology("Oralce");
        dto.setVersion("12.1");

        MatchedProduct db = new MatchedProduct();
        db.setName("Oracle");
        db.setVersion(Product.MinorVersion.builder().version("12.1").build());

        when(service.fuzzySearch(any(), any(), any())).thenReturn(Optional.of(db));

        boolean valid = validator.isValid(dto, null);

        assertTrue(valid);
    }
}
