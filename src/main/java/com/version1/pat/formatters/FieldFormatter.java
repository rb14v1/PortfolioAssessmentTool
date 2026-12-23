package com.version1.pat.formatters;

import java.lang.reflect.Field;

public interface FieldFormatter {

    public void format(Field field, Object o);
}
