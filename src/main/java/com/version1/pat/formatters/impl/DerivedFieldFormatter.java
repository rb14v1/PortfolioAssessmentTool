package com.version1.pat.formatters.impl;

import java.lang.reflect.Field;

import com.version1.pat.formatters.SingleFieldFormatter;
import com.version1.pat.validation.annotations.Derived;
import lombok.extern.slf4j.Slf4j;

/**
 * Set derived values to null on input so that they don't get mapped to the entity and therefore update the database
 */
@Slf4j
public class DerivedFieldFormatter implements SingleFieldFormatter {

    @Override
    public void format(Field field, Object o) {
        if(field.isAnnotationPresent(Derived.class)) {
            try {
                field.setAccessible(true);
                field.set(o, null);
            } catch (IllegalAccessException e) {
                log.error("format(): Access error for field " + field, e);
            }
        }
    }
}