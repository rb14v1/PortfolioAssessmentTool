package com.version1.pat.customer.portfolio.infrastructure;

import javax.validation.ConstraintViolation;
import javax.validation.Validation;
import javax.validation.Validator;
import javax.validation.ValidatorFactory;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

import static com.version1.pat.validation.ValidationConstants.INVALID_DATE_MESSAGE;
import static com.version1.pat.validation.ValidationConstants.INVALID_DECIMAL_NUMBER_MESSAGE;
import static com.version1.pat.validation.ValidationConstants.INVALID_WHOLE_NUMBER_MESSAGE;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.version1.pat.boot.config.ModelMapperConfig;
import com.version1.pat.customer.documents.DocumentType;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.modelmapper.ModelMapper;
import org.springframework.test.context.junit.jupiter.SpringExtension;

@ExtendWith(SpringExtension.class)
public class InfrastructureDtoTest {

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
        InfrastructureDto dto = new InfrastructureDto();
        Infrastructure infrastructure = new Infrastructure();
        dto.setStorage("1.1");
        mapper.map(dto, infrastructure);
        assertEquals(new BigDecimal("1.1"), infrastructure.getStorage());
    }

    @Test
    public void testValidationOfNumberFields() {
        InfrastructureDto dto = new InfrastructureDto();
        dto.setV1Ref("I1");

        //Test valid values pass validation checks
        dto.setStorage("1.1");
        dto.setUsedStorage("1");
        dto.setTier1StorageCount("2");
        dto.setTier2StorageCount("3");
        dto.setTier3StorageCount("4");
        dto.setTier4StorageCount("5");
        dto.setRam("6");
        dto.setUsedRam("5");
        dto.setActualMemoryUtilization("96.34");
        dto.setActualStorageUtilization("12.12");
        dto.setActualProcessorUtilization("100");
        dto.setMonthlyComputeCost("2310.12");
        dto.setMonthlyStorageCost("895.99");
        dto.setSsdCount("3");
        dto.setHddCount("1");
        Set<ConstraintViolation<InfrastructureDto>> violations = validator.validate(dto);
        assertEquals(0, violations.size());

        //Test invalid values do not pass
        dto.setStorage("21.12GB");
        dto.setUsedStorage("18GB");
        dto.setActualMemoryUtilization("96%");
        dto.setActualStorageUtilization("12%");
        dto.setActualProcessorUtilization("100%");
        dto.setMonthlyComputeCost("2,310.12");
        dto.setMonthlyStorageCost("€895.99");
        violations = validator.validate(dto);
        assertEquals(7, violations.size());
        assertEquals(INVALID_DECIMAL_NUMBER_MESSAGE, ((ConstraintViolation) violations.toArray()[0]).getMessage());

        dto = new InfrastructureDto();
        dto.setTier1StorageCount("1.2");
        dto.setTier2StorageCount("1.3");
        dto.setTier3StorageCount("1.4");
        dto.setTier4StorageCount("1.5");
        dto.setRam("1.5");
        dto.setUsedRam("1.6");
        violations = validator.validate(dto);
        assertEquals(6, violations.size());
        assertEquals(INVALID_WHOLE_NUMBER_MESSAGE, ((ConstraintViolation) violations.toArray()[0]).getMessage());

        dto = new InfrastructureDto();
        dto.setRam("1.1");
        violations = validator.validate(dto);
        assertEquals(1, violations.size());
        assertEquals(INVALID_WHOLE_NUMBER_MESSAGE, ((ConstraintViolation) violations.toArray()[0]).getMessage());
    }

    @Test
    public void testValidationOfEndOfLifeDate() {
        InfrastructureDto dto = new InfrastructureDto();
        dto.setV1Ref("I1");
        dto.setEndOfSupportDate("31/01/2023");
        Set<ConstraintViolation<InfrastructureDto>> violations = validator.validate(dto);
        assertEquals(0, violations.size());

        dto.setEndOfSupportDate("01/01/23");
        violations = validator.validate(dto);
        assertEquals(1, violations.size());
        assertEquals(INVALID_DATE_MESSAGE, ((ConstraintViolation) violations.toArray()[0]).getMessage());
    }

    @Test
    public void testNormaliseUnits_Azure_Migrate() {
        InfrastructureDto dto = new InfrastructureDto();
        dto.setRam("512");
        dto.setActualMemoryUtilization("85.23");
        dto.setStorage("255.1");
        dto.setActualStorageUtilization("21.99");

        dto.normaliseUnits(DocumentType.AZURE_MIGRATE);
        assertEquals("512", dto.getRam());
        assertEquals("436", dto.getUsedRam());
        assertEquals("255.1", dto.getStorage());
        assertEquals("56.10", dto.getUsedStorage());
    }

    @Test
    public void testNormaliseUnits_Offline_Portfolio() {
        InfrastructureDto dto = new InfrastructureDto();
        dto.setRam("512");
        dto.setUsedRam("386");
        dto.setStorage("255.1");
        dto.setUsedStorage("120.23");

        dto.normaliseUnits(DocumentType.OFFLINE_TEMPLATE);
        assertEquals("512", dto.getRam());
        assertEquals("386", dto.getUsedRam());
        assertEquals("255.1", dto.getStorage());
        assertEquals("120.23", dto.getUsedStorage());
    }

    @Test
    public void testNormaliseUnits_Movere() {
        InfrastructureDto dto = new InfrastructureDto();
        dto.setRam("512");
        dto.setUsedRam("386");
        dto.setStorage("255.1");
        dto.setUsedStorage("120.23");

        dto.normaliseUnits(DocumentType.MOVERE);
        assertEquals("524288", dto.getRam());
        assertEquals("395264", dto.getUsedRam());
        assertEquals("255.1", dto.getStorage());
        assertEquals("120.23", dto.getUsedStorage());
        assertEquals("75.39", dto.getActualMemoryUtilization());
        assertEquals("47.13", dto.getActualStorageUtilization());
    }

    @Test
    public void test_getNaturalKeys() {
        List<Field> keyFields = new InfrastructureDto().getNaturalKeys();
        assertEquals(3, keyFields.size());
        assertEquals("name", keyFields.get(0).getName());
        assertEquals("vmHost", keyFields.get(1).getName());
        assertEquals("environment", keyFields.get(2).getName());
    }

    @Test
    public void testNormaliseUnits_AWS_MIGRATION_EVALUATOR() {
        InfrastructureDto dto = new InfrastructureDto();
        dto.setNumOfCpus("12");
        dto.setCores("4");
        dto.setThreads("2");

        dto.normaliseUnits(DocumentType.AWS_MIGRATION_EVALUATOR);
        assertEquals("48", dto.getCores());
        assertEquals("96", dto.getThreads());

        InfrastructureDto dto1 = new InfrastructureDto();
        dto1.setNumOfCpus(null);
        dto1.setCores("4");
        dto1.setThreads("2");

        dto1.normaliseUnits(DocumentType.AWS_MIGRATION_EVALUATOR);
        assertEquals("4", dto1.getCores());
        assertEquals("8", dto1.getThreads());

        InfrastructureDto dto2 = new InfrastructureDto();
        dto2.setNumOfCpus(null);
        dto2.setCores("4");
        dto2.setThreads(null);

        dto2.normaliseUnits(DocumentType.AWS_MIGRATION_EVALUATOR);
        assertEquals("4", dto2.getCores());
        assertEquals(null, dto2.getThreads());
    }
}
