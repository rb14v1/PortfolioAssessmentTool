package com.version1.pat.customer.portfolio;

import javax.validation.ConstraintViolation;
import javax.validation.Validation;
import javax.validation.Validator;
import javax.validation.ValidatorFactory;
import java.lang.reflect.Field;
import java.util.List;
import java.util.Set;

import static com.version1.pat.validation.ValidationConstants.INVALID_APP_V1_REF_MESSAGE;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.version1.pat.customer.portfolio.application.ApplicationDto;
import com.version1.pat.customer.documents.DocumentType;
import lombok.Setter;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

public class DtoTest {

    @BeforeAll
    public static void setUp() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    public static void close() {
        factory.close();
    }
    
    private static Validator validator;
    private static ValidatorFactory factory;

    @Test
    public void testIsEmpty() {
        ApplicationDto dto = new ApplicationDto();
        assertTrue(dto.isEmptyRecord());
        dto.setAlias("A");
        assertFalse(dto.isEmptyRecord());
        dto.setAlias("");
        assertTrue(dto.isEmptyRecord());
        dto.setV1Ref("A1");
        assertFalse(dto.isEmptyRecord());
        dto.setV1Ref("");
        assertTrue(dto.isEmptyRecord());
        dto.setName("App 1");
        assertFalse(dto.isEmptyRecord());
        dto.setName("");
        assertTrue(dto.isEmptyRecord());
    }

    @Test
    public void testUpperCasedV1Ref() {
        Dto dto = new Dto() {
            public void normaliseUnits(DocumentType documentType) {
            }
        };
        dto.setV1Ref(" a1 ");
        assertEquals("A1", dto.getV1Ref());
        dto.setV1Ref("");
        assertEquals("", dto.getV1Ref());
        dto.setV1Ref(null);
        assertNull(dto.getV1Ref());
    }

    @Test
    public void testValidationOfV1Ref() {
        Dto dto = new Dto() {
            public void normaliseUnits(DocumentType documentType) {
            }
        };

        //Test that V1 Reference is an optional value
        Set<ConstraintViolation<Dto>> violations = validator.validate(dto);
        assertEquals(0, violations.size());

        //Test an invalid V1 Reference
        dto.setV1Ref("B1");
        violations = validator.validate(dto);
        assertEquals(1, violations.size());
        assertEquals(INVALID_APP_V1_REF_MESSAGE, ((ConstraintViolation<?>)violations.toArray()[0]).getMessage());

        //Test valid V1 Reference passes
        dto.setV1Ref("A1");
        violations = validator.validate(dto);
        assertEquals(0, violations.size());
    }

}

@Setter
class ConcreteDto extends Dto{
    @Identifier(priority = 1)
    String name;
    @Identifier(priority = 2)
    String environment;
    public void normaliseUnits(DocumentType documentType) {

    }
}

class DtoEqualsTest{

    @Test
    public void testEquals_SameObject() {
        ConcreteDto dto = new ConcreteDto();
        assertEquals(dto, dto);
    }

    @Test
    public void testEquals_CopiedObject() {
        ConcreteDto dto = new ConcreteDto();
        ConcreteDto dtoCopied = dto;
        assertEquals(dto, dtoCopied);
    }

    @Test
    public void testEquals_NullObject() {
        ConcreteDto dto = new ConcreteDto();
        assertFalse(dto.equals(null));
    }

    @Test
    public void testEquals_DifferentClass() {
        ConcreteDto dto = new ConcreteDto();
        Object o = new Object();
        assertFalse(dto.equals(o));
    }

    @Test
    public void testEquals_DifferentId() {
        ConcreteDto dto1 = new ConcreteDto();
        dto1.setId(1l);
        ConcreteDto dto2 = new ConcreteDto();
        dto2.setId(2l);
        assertFalse(dto1.equals(dto2));
    }

    @Test
    public void testEquals_DifferentNaturalKeyValue() {
        ConcreteDto dto1 = new ConcreteDto();
        dto1.setName("foo");
        dto1.setEnvironment("Dev");
        ConcreteDto dto2 = new ConcreteDto();
        dto2.setName("foo");
        dto2.setEnvironment("Test");
        assertFalse(dto1.equals(dto2));
    }

    @Test
    public void testEquals_SameIdAndDifferentNaturalKeyValue() {
        ConcreteDto dto1 = new ConcreteDto();
        dto1.setId(1l);
        dto1.setName("foo");
        ConcreteDto dto2 = new ConcreteDto();
        dto2.setId(1l);
        dto2.setName("bar");
        assertTrue(dto1.equals(dto2));
    }

    @Test
    public void testEquals_OnlyOneHasIdAndSameNaturalKeyValue() {
        ConcreteDto dto1 = new ConcreteDto();
        dto1.setId(1l);
        dto1.setName("foo");
        ConcreteDto dto2 = new ConcreteDto();
        dto2.setName("foo");
        assertTrue(dto1.equals(dto2));
    }
}

class DtoGetNaturalKeyValuesTest{
    @Test
    public void testGetNaturalKeyValue_withNullValues() {
        ConcreteDto dto = new ConcreteDto();
        String naturalKeyValue = dto.getNaturalKeyValue();
        assertEquals("", naturalKeyValue);
    }

    @Test
    public void testGetNaturalKeyValue_withEmptyValues() {
        ConcreteDto dto = new ConcreteDto();
        dto.setName("");
        dto.setEnvironment("");
        String naturalKeyValue = dto.getNaturalKeyValue();
        assertEquals("", naturalKeyValue);
    }

    @Test
    public void testGetNaturalKeyValue_withNonEmptyValues() {
        ConcreteDto dto = new ConcreteDto();
        dto.setName("name");
        dto.setEnvironment("environment");
        String naturalKeyValue = dto.getNaturalKeyValue();
        assertEquals("name-environment", naturalKeyValue);
    }

    @Test
    public void testGetNaturalKeyValue_withPartEmptyValues() {
        ConcreteDto dto = new ConcreteDto();
        dto.setName("name");
        String naturalKeyValue = dto.getNaturalKeyValue();
        assertEquals("name", naturalKeyValue);

        ConcreteDto dto2 = new ConcreteDto();
        dto2.setEnvironment("environment");
        String naturalKeyValue2 = dto2.getNaturalKeyValue();
        assertEquals("environment", naturalKeyValue2);
    }

    private void setEmptyValues(ConcreteDto dto) {
        List<Field> keyFields = dto.getNaturalKeys();
        keyFields.forEach(field -> {
            field.setAccessible(true);
            try {
                field.set(dto, "");
            } catch (IllegalAccessException e) {
                e.printStackTrace();
            }
        });
    }

    private void setNonEmptyValues(ConcreteDto dto) {
        List<Field> keyFields = dto.getNaturalKeys();
        for (int i = 0; i < keyFields.size(); i++) {
            Field field = keyFields.get(i);
            field.setAccessible(true);
            try {
                field.set(dto, "value"+i);
            } catch (IllegalAccessException e) {
                e.printStackTrace();
            }
        }
    }
}


