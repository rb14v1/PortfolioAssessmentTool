package com.version1.pat.formatters.impl;

import java.lang.reflect.Field;

import com.version1.pat.formatters.SingleFieldFormatter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class StringFieldFormatter implements SingleFieldFormatter {

    @Override
    public void format(Field field, Object o) {
        try {
            field.setAccessible(true);
            Object value = field.get(o);
            if (value instanceof String) {
                String strValue = (String) field.get(o);
                if (strValue != null) {
                    strValue = strValue.trim();
                    strValue = stripExcelSpecialValues(strValue);
                }
                field.set(o, strValue);
            }
        } catch (IllegalAccessException e) {
            log.error("format(): Access error for field " + field, e);
        }
    }

    private String stripExcelSpecialValues(String value) {
        return value.replaceAll("#N/A|#REF!|#VALUE!|#NAME\\?", "");
    }
}
