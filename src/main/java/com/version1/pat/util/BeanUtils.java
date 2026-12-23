package com.version1.pat.util;

import com.version1.pat.boot.exception.ApiException;
import lombok.extern.slf4j.Slf4j;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Slf4j
public abstract class BeanUtils {

    public static Object property(Object o, String fieldName) {
        try {
            List<Field> fields = getObjectFields(o);
            Optional<Field> field = Optional.ofNullable(fields.stream().filter(field1 -> field1.getName().equals(fieldName)).findAny().get());
            if (!(field.isPresent())) {
                throw new ApiException("Respected field " + fieldName + " on object " + o + " is not present");
            }
            field.get().setAccessible(true);
            return field.get().get(o);
        } catch (Exception e) {
            throw new ApiException("Exception accessing field " + fieldName + " on object " + o +": " + e.getMessage());
        }
    }

    public static String stringProperty(Object o, String fieldName) {
        return (String)property(o, fieldName);
    }

    public static List<Field> getNonNullFields(Object o) {
        List<Field> fields = new ArrayList<>();
        getObjectFields(o).forEach(field -> {
            try {
                field.setAccessible(true);
                Object value = field.get(o);
                if(value != null) {
                    fields.add(field);
                }
            } catch (IllegalAccessException e) {
                log.error("getNonNullFields(): Access error for field " + field, e);
            }
        });
        return fields;
    }

    static List<Field> getObjectFields(Object o) {
        List<Field> entireObjectFields = new ArrayList<>();
        entireObjectFields.addAll(List.of(o.getClass().getDeclaredFields()));
        entireObjectFields.addAll(List.of(o.getClass().getSuperclass().getDeclaredFields()));
        return entireObjectFields;
    }
}
