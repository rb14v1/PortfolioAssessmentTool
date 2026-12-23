package com.version1.pat.formatters;

import com.version1.pat.customer.documents.validation.ValidationMessage;
import com.version1.pat.customer.documents.validation.ValidationMessageService;
import com.version1.pat.customer.portfolio.component.ComponentDto;
import com.version1.pat.customer.portfolio.infrastructure.InfrastructureDto;
import com.version1.pat.formatters.impl.ProductFieldFormatter;
import com.version1.pat.lookups.products.MatchedProduct;
import com.version1.pat.lookups.products.Product;
import com.version1.pat.lookups.products.ProductCategory;
import com.version1.pat.lookups.products.ProductsService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class ProductFieldFormatterTest {

    private ProductsService productsService;
    private ValidationMessageService validationMessageService;
    private ProductFieldFormatter formatter;

    @BeforeEach
    public void setup() {
        this.productsService = mock(ProductsService.class);
        this.validationMessageService = mock(ValidationMessageService.class);
        formatter = new ProductFieldFormatter(productsService, validationMessageService);
    }

    @Test
    public void test_format_os() {
        InfrastructureDto dto = new InfrastructureDto();
        dto.setOperatingSystem("RHEL");
        dto.setOperatingSystemVersion("7.1");

        MatchedProduct os = new MatchedProduct();
        os.setName("Red Hat Enterprise Linux");
        os.setVersion(Product.MinorVersion.builder().version("7.1").build());
        when(productsService.fuzzySearch(ProductCategory.OS, dto.getOperatingSystem(), dto.getOperatingSystemVersion())).thenReturn(Optional.of(os));
        when(validationMessageService.recordAutoCorrection(dto, "operatingSystem", dto.getOperatingSystem(), os.getName())).thenReturn(new ValidationMessage());

        formatter.format(dto);
        assertEquals("Red Hat Enterprise Linux", dto.getOperatingSystem());
        assertEquals("7.1", dto.getOperatingSystemVersion());
    }

    @Test
    public void test_format_db() {
        ComponentDto dto = new ComponentDto();
        dto.setComponentTechnology("Orcle");
        dto.setVersion("12.1");

        MatchedProduct db = new MatchedProduct();
        db.setName("Oracle");
        db.setVersion(Product.MinorVersion.builder().version("12.1").build());
        when(productsService.fuzzySearch(ProductCategory.DB, dto.getComponentTechnology(), dto.getVersion())).thenReturn(Optional.of(db));

        formatter.format(dto);
        assertEquals("Oracle", dto.getComponentTechnology());
        assertEquals("12.1", dto.getVersion());
    }
}
