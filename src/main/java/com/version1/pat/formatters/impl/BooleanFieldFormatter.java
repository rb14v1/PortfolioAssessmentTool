package com.version1.pat.formatters.impl;

import java.lang.reflect.Field;

import com.version1.pat.formatters.SingleFieldFormatter;
import com.version1.pat.util.StringUtils;
import com.version1.pat.validation.annotations.Boolean;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class BooleanFieldFormatter implements SingleFieldFormatter {

    @Override
    public void format(Field field, Object o) {
        if(field.isAnnotationPresent(Boolean.class)) {
            try {
                field.setAccessible(true);
                String originalStringValue = (String)field.get(o);
                java.lang.Boolean booleanValue = StringUtils.toBoolean(originalStringValue);
                String newStringValue = booleanValue != null ? booleanValue.toString() : null;
                field.set(o, newStringValue);
            } catch (IllegalAccessException e) {
                log.error("format(): Access error for field " + field, e);
            }
        }
    }
}
