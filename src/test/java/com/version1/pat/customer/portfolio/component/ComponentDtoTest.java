package com.version1.pat.customer.portfolio.component;

import javax.validation.ConstraintViolation;
import javax.validation.Validation;
import javax.validation.Validator;
import javax.validation.ValidatorFactory;
import java.math.BigDecimal;
import java.util.Set;

import static com.version1.pat.validation.ValidationConstants.INVALID_DATE_MESSAGE;
import static com.version1.pat.validation.ValidationConstants.INVALID_DECIMAL_NUMBER_MESSAGE;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.version1.pat.boot.config.ModelMapperConfig;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.modelmapper.ModelMapper;
import org.springframework.test.context.junit.jupiter.SpringExtension;

@ExtendWith(SpringExtension.class)
public class ComponentDtoTest {

    private static Validator validator;
    private static ValidatorFactory factory;
    private static ModelMapper mapper;

    @BeforeAll
    public static void setUp() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
        mapper = new ModelMapperConfig().modelMapper();
    }

    @AfterAll
    public static void close() {
        factory.close();
    }

    @Test
    public void testModelMapperCanMapStringsToOtherTypes() {
        ComponentDto dto = new ComponentDto();
        Component component = new Component();
        dto.setDatabaseSize("1");
        mapper.map(dto, component);
        assertEquals(BigDecimal.valueOf(1), component.getDatabaseSize());
    }

    @Test
    public void testValidationOfNumberFields() {
        ComponentDto dto = new ComponentDto();
        dto.setV1Ref("C1");

        //Test valid values pass validation checks
        dto.setDatabaseSize("1");
        Set<ConstraintViolation<ComponentDto>> violations = validator.validate(dto);
        assertEquals(0, violations.size());

        //Test valid values pass validation checks
        dto.setDatabaseSize("1.12");
        violations = validator.validate(dto);
        assertEquals(0, violations.size());

        //Test invalid values do not pass
        dto.setDatabaseSize("One");
        violations = validator.validate(dto);
        assertEquals(1, violations.size());
        assertEquals(INVALID_DECIMAL_NUMBER_MESSAGE, ((ConstraintViolation) violations.toArray()[0]).getMessage());
    }

    @Test
    public void testValidationOfEndOfLifeDate() {
        ComponentDto dto = new ComponentDto();
        dto.setV1Ref("C1");
        dto.setEndOfSupportDate("31/01/2023");
        Set<ConstraintViolation<ComponentDto>> violations = validator.validate(dto);
        assertEquals(0, violations.size());

        dto.setEndOfSupportDate("01/01/23");
        violations = validator.validate(dto);
        assertEquals(1, violations.size());
        assertEquals(INVALID_DATE_MESSAGE, ((ConstraintViolation) violations.toArray()[0]).getMessage());
    }

    @Test
    public void testValidationOfDatabaseSize() {
        ComponentDto dto = new ComponentDto();
        dto.setV1Ref("C1");
        dto.setDatabaseSize("12.34");
        Set<ConstraintViolation<ComponentDto>> violations = validator.validate(dto);
        assertEquals(0, violations.size());
    }

}
