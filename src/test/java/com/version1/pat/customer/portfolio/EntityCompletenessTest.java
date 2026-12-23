package com.version1.pat.customer.portfolio;

import com.version1.pat.customer.portfolio.application.Application;
import com.version1.pat.customer.portfolio.component.Component;
import com.version1.pat.customer.portfolio.dependency.Dependency;
import com.version1.pat.customer.portfolio.entitycompleteness.EntityCompleteness;
import com.version1.pat.customer.portfolio.entitycompleteness.RequiredForCompleteness;
import com.version1.pat.customer.portfolio.infrastructure.Infrastructure;
import lombok.*;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class EntityCompletenessTest {

    @SneakyThrows
    @Test
    void testGetCompletenessWithCompleteSimpleObject() throws IllegalAccessException {
        SimpleClass obj = new SimpleClass();
        obj.setCity("London");
        obj.setCountry("England");
        setInScope(obj);
        obj.calculateEntityCompleteness();
        assertEquals(100, dataCompleteDerived(obj));
    }

    @SneakyThrows
    @Test
    void testGetCompletenessWithPartCompleteSimpleObjectWithEmptyString() throws IllegalAccessException {
        SimpleClass obj = new SimpleClass();
        obj.setCity("");
        obj.setCountry("England");
        setInScope(obj);
        obj.calculateEntityCompleteness();
        assertEquals(50, dataCompleteDerived(obj));
    }

    @SneakyThrows
    @Test
    void testGetCompletenessWithPartCompleteSimpleObjectWithNullString() throws IllegalAccessException {
        SimpleClass obj = new SimpleClass();
        obj.setCity(null);
        obj.setCountry("England");
        setInScope(obj);
        obj.calculateEntityCompleteness();
        assertEquals(50, dataCompleteDerived(obj));
    }

    @SneakyThrows
    @Test
    void testGetCompletenessWithEmptySimpleObject() throws IllegalAccessException {
        SimpleClass obj = new SimpleClass();
        setInScope(obj);
        obj.calculateEntityCompleteness();
        assertEquals(0, dataCompleteDerived(obj));
    }

    @SneakyThrows
    @Test
    void testGetCompletenessWithCompleteSimpleObjectWithNonStringProperty() throws IllegalAccessException {
        SimpleClassWithNonStringProperty obj = new SimpleClassWithNonStringProperty();
        obj.setCity("London");
        obj.setCountry("England");
        obj.setRank(1);
        setInScope(obj);
        obj.calculateEntityCompleteness();
        assertEquals(100, dataCompleteDerived(obj));
    }

    @SneakyThrows
    @Test
    void testGetCompletenessWithCompleteSimpleObjectWithNonStringPropertyAsNull() {
        SimpleClassWithNonStringProperty obj = new SimpleClassWithNonStringProperty();
        obj.setCity("London");
        obj.setCountry("England");
        obj.setRank(null);
        setInScope(obj);
        obj.calculateEntityCompleteness();
        assertEquals(66, dataCompleteDerived(obj));
    }
    @SneakyThrows
    @Test
    void testGetCompletenessWithNoCompletenessPropertyEmpty() throws IllegalAccessException {
        NoRequiredForEntityCompletenessPropertyClass obj = new NoRequiredForEntityCompletenessPropertyClass();
        setInScope(obj);
        obj.calculateEntityCompleteness();
        assertEquals(100, dataCompleteDerived(obj));
    }

    @SneakyThrows
    @Test
    void testGetCompletenessWithNoCompletenessProperty() {
        NoRequiredForEntityCompletenessPropertyClass obj = new NoRequiredForEntityCompletenessPropertyClass();
        obj.setComments("just comments");
        setInScope(obj);
        obj.calculateEntityCompleteness();
        assertEquals(100, dataCompleteDerived(obj));
    }

    @Test
    public void testGetCompletenessInScopeIsFalse() throws IllegalAccessException {
        Infrastructure infra = new Infrastructure();
        infra.setInScope(false);
        infra.calculateEntityCompleteness();
        assertEquals(0, infra.getDataCompletenessDerived());
    }

    public int dataCompleteDerived(Object obj) throws NoSuchFieldException, IllegalAccessException {
        Field dataCompleteDerived = obj.getClass().getSuperclass().getDeclaredField("dataCompletenessDerived");
        dataCompleteDerived.setAccessible(true);
        return (int) dataCompleteDerived.get(obj);
    }

    public Object setInScope(Object obj) throws NoSuchFieldException, IllegalAccessException {
        Field inScope = obj.getClass().getSuperclass().getDeclaredField("inScope");
        inScope.setAccessible(true);
        inScope.set(obj, true);
        return obj;
    }

}

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
class SimpleClass extends Entity implements EntityCompleteness {
    @RequiredForCompleteness
    private String city;

    @RequiredForCompleteness
    private String country;

    private String comments;

    @Override
    public EntityType getEntityType() {
        return EntityType.valueOf("custom");
    }

    @Override
    public String getEntityReference() {
        return this.comments;
    }
}

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
class SimpleClassWithNonStringProperty extends Entity implements EntityCompleteness {
    @RequiredForCompleteness
    private String city;

    @RequiredForCompleteness
    private String country;

    @RequiredForCompleteness
    private Integer rank;

    @Override
    public EntityType getEntityType() {
        return EntityType.valueOf("custom");
    }

    @Override
    public String getEntityReference() {
        return this.city;
    }
}

@Getter
@Setter
@NoArgsConstructor
class NoRequiredForEntityCompletenessPropertyClass extends Entity implements EntityCompleteness {
    private String comments;

    @Override
    public EntityType getEntityType() {
        return EntityType.valueOf("custom");
    }

    @Override
    public String getEntityReference() {
        return this.comments;
    }
}
