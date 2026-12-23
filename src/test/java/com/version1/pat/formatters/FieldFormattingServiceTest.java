package com.version1.pat.formatters;

import com.version1.pat.customer.AuditInfo;
import com.version1.pat.customer.CustomerDto;
import com.version1.pat.customer.documents.validation.ValidationMessageService;
import com.version1.pat.customer.portfolio.DtoList;
import com.version1.pat.customer.portfolio.application.ApplicationDto;
import com.version1.pat.customer.portfolio.component.ComponentDto;
import com.version1.pat.customer.portfolio.dependency.DependencyDto;
import com.version1.pat.customer.portfolio.component.ComponentDto;
import com.version1.pat.customer.portfolio.infrastructure.InfrastructureDto;
import com.version1.pat.formatters.impl.*;
import com.version1.pat.lookups.products.MatchedProduct;
import com.version1.pat.lookups.products.Product;
import com.version1.pat.lookups.products.ProductCategory;
import com.version1.pat.lookups.products.ProductsService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class FieldFormattingServiceTest {

    private FieldFormattingService fieldFormattingService;

    private ProductsService productsService;

    private ValidationMessageService validationMessageService;

    @BeforeEach
    public void init() {
        List<SingleFieldFormatter> singleFieldFormatters = new ArrayList<>();
        singleFieldFormatters.add(new StringFieldFormatter());
        singleFieldFormatters.add(new BooleanFieldFormatter());
        singleFieldFormatters.add(new DateFieldFormatter());
        singleFieldFormatters.add(new DerivedFieldFormatter());
        List<MultiFieldFormatter> multiFieldFormatters = new ArrayList<>();
        productsService = mock(ProductsService.class);
        validationMessageService = mock(ValidationMessageService.class);
        multiFieldFormatters.add(new ProductFieldFormatter(productsService, validationMessageService));
        fieldFormattingService = new FieldFormattingService(singleFieldFormatters, multiFieldFormatters);
    }

    @Test
    public void testStringFormatterIsFirstInList() {
        List<SingleFieldFormatter> singleFieldFormatters = new ArrayList<>();
        singleFieldFormatters.add(new BooleanFieldFormatter());
        singleFieldFormatters.add(new StringFieldFormatter());
        singleFieldFormatters.add(new DateFieldFormatter());
        List<MultiFieldFormatter> multiFieldFormatters = new ArrayList<>();
        multiFieldFormatters.add(new ProductFieldFormatter(productsService, validationMessageService));
        fieldFormattingService = new FieldFormattingService(singleFieldFormatters, multiFieldFormatters);

        List<SingleFieldFormatter> formattersSorted = (List<SingleFieldFormatter>) ReflectionTestUtils.getField(fieldFormattingService, "singleFieldFormatters");
        assertTrue(formattersSorted.get(0) instanceof StringFieldFormatter);
    }

    @Test
    public void testStringFormatter() {
        ApplicationDto dto = new ApplicationDto();
        dto.setAlias("#N/A");
        assertEquals("#N/A", dto.getAlias());

        fieldFormattingService.format(dto);
        assertEquals("",dto.getAlias());

        dto.setAlias("#N/A ");
        fieldFormattingService.format(dto);
        assertEquals("",dto.getAlias());

        dto.setAlias(" #N/A ");
        fieldFormattingService.format(dto);
        assertEquals("",dto.getAlias());


        dto.setAlias("#REF!");
        assertEquals("#REF!", dto.getAlias());
        fieldFormattingService.format(dto);
        assertEquals("",dto.getAlias());

        dto.setAlias("#REF! ");
        fieldFormattingService.format(dto);
        assertEquals("",dto.getAlias());

        dto.setAlias(" #REF! ");
        fieldFormattingService.format(dto);
        assertEquals("",dto.getAlias());

        dto.setAlias("Alias");
        fieldFormattingService.format(dto);
        assertEquals("Alias", dto.getAlias());
    }

    @Test
    public void testDateFormatter() {
        ApplicationDto dto = new ApplicationDto();

        dto.setEndOfLifeDate("");
        fieldFormattingService.format(dto);
        assertEquals("",dto.getEndOfLifeDate());

        dto.setEndOfLifeDate(null);
        fieldFormattingService.format(dto);
        assertNull(dto.getEndOfLifeDate());

        dto.setEndOfLifeDate("#REF!");
        fieldFormattingService.format(dto);
        assertEquals("",dto.getEndOfLifeDate());

        dto.setEndOfLifeDate("#N/A");
        fieldFormattingService.format(dto);
        assertEquals("",dto.getEndOfLifeDate());

    }

    @Test
    public void testVariousDateFormatsSupported() {
        ApplicationDto dto = new ApplicationDto();

        dto.setEndOfLifeDate("2023-01-01");
        fieldFormattingService.format(dto);
        assertEquals("01/01/2023", dto.getEndOfLifeDate());

        dto.setEndOfLifeDate("2023-12-31");
        fieldFormattingService.format(dto);
        assertEquals("31/12/2023", dto.getEndOfLifeDate());

        dto.setEndOfLifeDate("2023-APR-01");
        fieldFormattingService.format(dto);
        assertEquals("01/04/2023", dto.getEndOfLifeDate());

        dto.setEndOfLifeDate("2023-apr-01");
        fieldFormattingService.format(dto);
        assertEquals("01/04/2023", dto.getEndOfLifeDate());

        dto.setEndOfLifeDate("09/JAN/2030");
        fieldFormattingService.format(dto);
        assertEquals("09/01/2030", dto.getEndOfLifeDate());

        dto.setEndOfLifeDate("2023/DEC/01");
        fieldFormattingService.format(dto);
        assertEquals("01/12/2023", dto.getEndOfLifeDate());

        dto.setEndOfLifeDate("Unknown");
        fieldFormattingService.format(dto);
        assertEquals("Unknown", dto.getEndOfLifeDate());
    }

    @Test
    public void testBooleanFormatter() {
        ApplicationDto dto = new ApplicationDto();
        dto.setPublicFacing("yes");
        fieldFormattingService.format(dto);
        assertEquals("true", dto.getPublicFacing());

        dto.setPublicFacing("Yes");
        fieldFormattingService.format(dto);
        assertEquals("true", dto.getPublicFacing());

        dto.setPublicFacing("y");
        fieldFormattingService.format(dto);
        assertEquals("true", dto.getPublicFacing());

        dto.setPublicFacing("y");
        fieldFormattingService.format(dto);
        assertEquals("true", dto.getPublicFacing());

        dto.setPublicFacing("No");
        fieldFormattingService.format(dto);
        assertEquals("false", dto.getPublicFacing());

        dto.setPublicFacing("no");
        fieldFormattingService.format(dto);
        assertEquals("false", dto.getPublicFacing());

        dto.setPublicFacing("N");
        fieldFormattingService.format(dto);
        assertEquals("false", dto.getPublicFacing());

        dto.setPublicFacing("n");
        fieldFormattingService.format(dto);
        assertEquals("false", dto.getPublicFacing());

        dto.setPublicFacing(null);
        fieldFormattingService.format(dto);
        assertNull( dto.getPublicFacing());

        dto.setPublicFacing("");
        fieldFormattingService.format(dto);
        assertNull( dto.getPublicFacing());

        dto.setPublicFacing(" ");
        fieldFormattingService.format(dto);
        assertNull( dto.getPublicFacing());

        dto.setPublicFacing("wrong value");
        fieldFormattingService.format(dto);
        assertNull( dto.getPublicFacing());
    }

    @Test
    public void testOSFormatter() {
        InfrastructureDto dto = new InfrastructureDto();
        dto.setOperatingSystem("RHEL");
        dto.setOperatingSystemVersion("7.1");

        MatchedProduct os = new MatchedProduct();
        os.setName("Red Hat Enterprise Linux");
        os.setVersion(Product.MinorVersion.builder().version("7.1").build());
        when(productsService.fuzzySearch(ProductCategory.OS, dto.getOperatingSystem(), dto.getOperatingSystemVersion())).thenReturn(Optional.of(os));

        fieldFormattingService.format(dto);
        assertEquals("Red Hat Enterprise Linux", dto.getOperatingSystem());
        assertEquals("7.1", dto.getOperatingSystemVersion());
    }

    @Test
    public void testDBFormatter() {
        ComponentDto dto = new ComponentDto();
        dto.setComponentTechnology("Orcle");
        dto.setVersion("12.1");

        MatchedProduct db = new MatchedProduct();
        db.setName("Oracle");
        db.setVersion(Product.MinorVersion.builder().version("12.1").build());
        when(productsService.fuzzySearch(ProductCategory.DB, dto.getComponentTechnology(), dto.getVersion())).thenReturn(Optional.of(db));

        fieldFormattingService.format(dto);
        assertEquals("Oracle", dto.getComponentTechnology());
        assertEquals("12.1", dto.getVersion());
    }

    @Test
    public void testCustomerDto() {
        CustomerDto customerDto = new CustomerDto();
        customerDto.setCustomerName("Cust");
        customerDto.setAuditInfo(new AuditInfo());
        customerDto.setApplications(new DtoList<ApplicationDto>());
        customerDto.setComponents(new DtoList<ComponentDto>());
        customerDto.setInfrastructures(new DtoList<InfrastructureDto>());
        customerDto.setDependencies(new DtoList<DependencyDto>());
        customerDto.setBusinessCapabilities(new HashSet<>());

        fieldFormattingService.format(customerDto);

        assertEquals("Cust", customerDto.getCustomerName());
        assertNull(customerDto.getAuditInfo());
        assertNull(customerDto.getApplications());
        assertNull(customerDto.getComponents());
        assertNull(customerDto.getInfrastructures());
        assertNull(customerDto.getDependencies());
        assertNull(customerDto.getBusinessCapabilities());
    }
}
