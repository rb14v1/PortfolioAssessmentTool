package com.version1.pat.formatters.impl;

import java.lang.reflect.Field;

import com.version1.pat.formatters.SingleFieldFormatter;
import com.version1.pat.validation.annotations.Date;
import com.version1.pat.util.DateUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class DateFieldFormatter implements SingleFieldFormatter {

    @Override
    public void format(Field field, Object o) {
        if(field.isAnnotationPresent(Date.class)) {
            try {
                field.setAccessible(true);
                field.set(o, DateUtils.getNormalisedDateString( (String)field.get(o)));
            } catch (IllegalAccessException e) {
                log.error("format(): Access error for field " + field, e);
            }
        }
    }
}
