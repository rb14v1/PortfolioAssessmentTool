package com.version1.pat.util;

import org.junit.jupiter.api.Test;

import java.lang.reflect.InvocationTargetException;

import static org.junit.jupiter.api.Assertions.*;

public class StringUtilsTest {

    @Test
    public void test_join(){
        assertEquals("Windows 10", StringUtils.join(" ", "Windows", "10"));
        assertEquals("Windows 10", StringUtils.join(" ", "Windows", "10 "));
        assertEquals("Windows", StringUtils.join(" ", "Windows", null));
        assertEquals("10", StringUtils.join(" ", null, "10"));
        assertEquals("", StringUtils.join(" ", "", ""));
        assertEquals("", StringUtils.join(" ", null, null));
    }

    @Test
    public void test_badVersionMatch() {
        assertEquals(false, StringUtils.isMajorMinorMismatch("1", "1"));
        assertEquals(false, StringUtils.isMajorMinorMismatch("1.1", "1.1"));
        assertEquals(false, StringUtils.isMajorMinorMismatch(null, "1.1"));
        assertEquals(false, StringUtils.isMajorMinorMismatch("1", null));
        assertEquals(false, StringUtils.isMajorMinorMismatch("1", "1.0"));
        assertEquals(false, StringUtils.isMajorMinorMismatch("Debian 6.0.1", "6.0.1"));
        assertEquals(false, StringUtils.isMajorMinorMismatch("RHEL 1 (arm)", "1.0"));
        assertEquals(true, StringUtils.isMajorMinorMismatch("RHEL 1.1 (arm)", "1.0"));
        assertEquals(true, StringUtils.isMajorMinorMismatch("1", "1.1"));
        assertEquals(true, StringUtils.isMajorMinorMismatch("1.1", "1"));
        assertEquals(true, StringUtils.isMajorMinorMismatch("1.1", "1.0"));

    }

    @Test
    public void test_getVersionNumber() {
        assertEquals("1", StringUtils.getVersionNumber("RHEL 1"));
        assertEquals("1.0", StringUtils.getVersionNumber("RHEL 1.0"));
        assertEquals("1.1", StringUtils.getVersionNumber("RHEL 1.1"));
        assertEquals("1.1", StringUtils.getVersionNumber("RHEL 1.1 arm"));
    }

}
