package com.version1.pat.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

public class UnitUtilsTest {

    @Test
    public void test_gigabytesToMegabytes() {
        assertNull(UnitUtils.gigabytesToMegabytes(null));
        assertNull(UnitUtils.gigabytesToMegabytes(""));
        assertNull(UnitUtils.gigabytesToMegabytes(" "));
        assertNull(UnitUtils.gigabytesToMegabytes("two"));
        assertNull(UnitUtils.gigabytesToMegabytes("2 GB"));
        assertNull(UnitUtils.gigabytesToMegabytes("2GB"));

        assertEquals("1024", UnitUtils.gigabytesToMegabytes("1"));
        assertEquals("1536", UnitUtils.gigabytesToMegabytes("1.5"));
        assertEquals("1372", UnitUtils.gigabytesToMegabytes("1.34"));
        assertEquals("2877", UnitUtils.gigabytesToMegabytes("2.81"));

        //test round half up
        assertEquals("2888", UnitUtils.gigabytesToMegabytes("2.82"));
    }

    @Test
    public void test_percentageUsage() {
        assertNull(UnitUtils.calculatePercentageUsage(null, null));
        assertNull(UnitUtils.calculatePercentageUsage("", ""));
        assertNull(UnitUtils.calculatePercentageUsage(null, "1"));
        assertNull(UnitUtils.calculatePercentageUsage("", "1"));
        assertNull(UnitUtils.calculatePercentageUsage("one", "1"));
        assertNull(UnitUtils.calculatePercentageUsage("one", "two"));

        assertEquals("50.00", UnitUtils.calculatePercentageUsage("100", "50"));
        assertEquals("39.00", UnitUtils.calculatePercentageUsage("100", "39"));
        assertEquals("100.00", UnitUtils.calculatePercentageUsage("100", "100"));
        assertEquals("85.36", UnitUtils.calculatePercentageUsage("100", "85.36"));

        assertEquals("34.14", UnitUtils.calculatePercentageUsage("250", "85.36"));

        assertEquals("34.14", UnitUtils.calculatePercentageUsage("250", "85.36"));
        assertEquals("75.39", UnitUtils.calculatePercentageUsage("512", "386"));
        assertEquals("47.13", UnitUtils.calculatePercentageUsage("255.1", "120.23"));
    }

    @Test
    public void test_utilisationToGigabyte() {
        assertNull(UnitUtils.utilisationToGigabyte(null, null));
        assertNull(UnitUtils.utilisationToGigabyte("", ""));
        assertNull(UnitUtils.utilisationToGigabyte("", null));
        assertNull(UnitUtils.utilisationToGigabyte(null, ""));
        assertNull(UnitUtils.utilisationToGigabyte("12GB", "50"));
        assertNull(UnitUtils.utilisationToGigabyte("12", "50%"));

        assertEquals("50.00", UnitUtils.utilisationToGigabyte("100", "50"));
        assertEquals("10.00", UnitUtils.utilisationToGigabyte("100", "10"));
        assertEquals("108.00", UnitUtils.utilisationToGigabyte("120", "90"));
        assertEquals("78.49", UnitUtils.utilisationToGigabyte("120.31", "65.24"));
        assertEquals("168.67", UnitUtils.utilisationToGigabyte("255.1", "66.12"));
    }

    @Test
    public void test_utilisationToMegabyte() {
        assertNull(UnitUtils.utilisationToMegabyte(null, null));
        assertNull(UnitUtils.utilisationToMegabyte("", ""));
        assertNull(UnitUtils.utilisationToMegabyte("", null));
        assertNull(UnitUtils.utilisationToMegabyte(null, ""));
        assertNull(UnitUtils.utilisationToMegabyte("12GB", "50"));
        assertNull(UnitUtils.utilisationToMegabyte("12", "50%"));

        assertEquals("50", UnitUtils.utilisationToMegabyte("100", "50"));
        assertEquals("10", UnitUtils.utilisationToMegabyte("100", "10"));
        assertEquals("108", UnitUtils.utilisationToMegabyte("120", "90"));
        assertEquals("78", UnitUtils.utilisationToMegabyte("120.31", "65.24"));
        // rounded up
        assertEquals("169", UnitUtils.utilisationToMegabyte("255.1", "66.12"));
    }
}
