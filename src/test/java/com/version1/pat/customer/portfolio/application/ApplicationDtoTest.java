package com.version1.pat.customer.portfolio.application;

import javax.validation.ConstraintViolation;
import javax.validation.Validation;
import javax.validation.Validator;
import javax.validation.ValidatorFactory;
import java.util.Set;

import static com.version1.pat.validation.ValidationConstants.INVALID_DATE_MESSAGE;
import static com.version1.pat.validation.ValidationConstants.INVALID_WHOLE_NUMBER_MESSAGE;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.version1.pat.boot.config.ModelMapperConfig;
import com.version1.pat.customer.portfolio.component.ComponentDto;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.modelmapper.ModelMapper;
import org.springframework.test.context.junit.jupiter.SpringExtension;

@ExtendWith(SpringExtension.class)
public class ApplicationDtoTest {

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
        ApplicationDto dto = new ApplicationDto();
        dto.setAverageSupportCallsPerMonth("50");

        Application application = new Application();
        mapper.map(dto, application);

        assertEquals(50, application.getAverageSupportCallsPerMonth());
    }

    @Test
    public void testValidationOfNumberFields() {
        ApplicationDto dto = new ApplicationDto();
        dto.setV1Ref("A1");

        //Test valid values pass validation checks
        dto.setAverageSupportCallsPerMonth("6");
        dto.setUserCount("7");
        Set<ConstraintViolation<ApplicationDto>> violations = validator.validate(dto);
        System.out.println("Violations: " + violations);
        assertEquals(0, violations.size());

        //Test invalid values do not pass
        dto.setAverageSupportCallsPerMonth("six");
        dto.setUserCount("seven");
        violations = validator.validate(dto);
        assertEquals(2, violations.size());
        assertEquals(INVALID_WHOLE_NUMBER_MESSAGE, ((ConstraintViolation) violations.toArray()[0]).getMessage());

        dto = new ApplicationDto();
        dto.setAverageSupportCallsPerMonth("250");
        violations = validator.validate(dto);
        assertEquals(0, violations.size());
    }

    @Test
    public void testValidationOfEndOfLifeDate() {
        ApplicationDto dto = new ApplicationDto();
        dto.setV1Ref("A1");
        dto.setEndOfLifeDate("31/01/2023");
        Set<ConstraintViolation<ApplicationDto>> violations = validator.validate(dto);
        assertEquals(0, violations.size());

        dto.setEndOfLifeDate("01/01/23");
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
