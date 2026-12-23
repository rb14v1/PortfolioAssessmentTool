package com.version1.pat.formatters;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.version1.pat.formatters.impl.StringFieldFormatter;
import com.version1.pat.customer.portfolio.application.ApplicationDto;
import org.junit.jupiter.api.Test;

public class StringFieldFormatterTest {

    @Test
    public void testSpecialCharsAreStripped() {
        checkSpecialCharIsStripped("#N/A");
        checkSpecialCharIsStripped("#REF!");
        checkSpecialCharIsStripped("#NAME?");
        checkSpecialCharIsStripped("#VALUE!");
    }

    @Test
    public void testWhiteSpaceIsStripped() {
        assertEquals("My alias", getFormattedValue(" My alias"));
        assertEquals("My alias", getFormattedValue("  My alias"));
        assertEquals("My alias", getFormattedValue("My alias "));
        assertEquals("My alias", getFormattedValue("My alias  "));
        assertEquals("My alias", getFormattedValue("  My alias  "));
    }

    @Test
    public void testNullIsOK() {
        assertNull(getFormattedValue(null));
    }

    @Test
    public void testEmptyValueIsConvertedToNull() {
        assertEquals("",getFormattedValue(""));
        assertEquals("",getFormattedValue(" "));
        assertEquals("",getFormattedValue("  "));
        //TODO - I believe there may be a bug here. If I nullify a field, then it won't be mapped. So how does a user clear a field with a value?
    }

    @Test
    public void testNormalValueIsNotTouched() {
        assertEquals("My alias", getFormattedValue("My alias"));
    }

    private void checkSpecialCharIsStripped(String value) {
        assertEquals("",getFormattedValue(value));
    }

    private String getFormattedValue(String value) {
        ApplicationDto dto = new ApplicationDto();
        dto.setAlias(value);
        new StringFieldFormatter().format( Arrays.stream(dto.getClass().getDeclaredFields()).filter(field -> {return field.getName().equals(
                "alias");}).findFirst().get()
            , dto);
        return dto.getAlias();
    }
}
