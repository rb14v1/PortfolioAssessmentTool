package com.version1.pat.formatters;

import java.lang.reflect.Field;

public interface SingleFieldFormatter {

    void format(Field field, Object o);
}
