package com.version1.pat.util;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

public class DateUtilsTest {


    @Test
    public void testStringToDate_InvalidFormatReturnsNull() {
        assertNull(DateUtils.stringToDate(""));
        assertNull(DateUtils.stringToDate(" "));
        assertNull(DateUtils.stringToDate("2022-12-01"));
    }

    @Test
    public void testStringToDate() {
        Calendar cal = Calendar.getInstance();
        cal.setTime(DateUtils.stringToDate("31/01/2023"));

        assertEquals(31, cal.get(Calendar.DATE));
        assertEquals(0, cal.get(Calendar.MONTH)); // zero based indexing for calendar month
        assertEquals(2023, cal.get(Calendar.YEAR));
    }

    @Test
    public void testDateToString() throws ParseException {
        String dateString = DateUtils.dateToString(DateUtils.stringToDate("31/01/2023"));
        assertEquals("31/01/2023", dateString);
    }

    @Test
    public void testDateToString_NullHandled() throws ParseException {
        assertNull(DateUtils.dateToString(null));
    }

    @Test
    public void testDateFormatting() {

        // Date month year patterns
        assertEquals("01/04/2023", DateUtils.getNormalisedDateString("01/04/2023"));    // dd/MM/yyyy
        assertEquals("01/04/2023", DateUtils.getNormalisedDateString("01-04-2023"));    // dd-MM-yyyy
        assertEquals("01/04/2023", DateUtils.getNormalisedDateString("01/Apr/2023"));   // dd/MMM/yyyy
        assertEquals("01/04/2023", DateUtils.getNormalisedDateString("01-Apr-2023"));   // dd-MMM-yyyy

        // Year month date patterns
        assertEquals("01/04/2023", DateUtils.getNormalisedDateString("2023-APR-01"));   // yyyy-MMM-dd
        assertEquals("01/04/2023", DateUtils.getNormalisedDateString("2023/APR/01"));   // yyyy/MMM/dd
        assertEquals("01/04/2023", DateUtils.getNormalisedDateString("2023-04-01"));    // yyyy-MM-dd
        assertEquals("11/11/2022", DateUtils.getNormalisedDateString("2022-11-11T00:00:00"));
        assertEquals("01/04/2023", DateUtils.getNormalisedDateString("2023-04-01T00:00:00"));    // yyyy-MM-ddTHH:mm:ss
        assertEquals("01/04/2023", DateUtils.getNormalisedDateString("2023-04-01T23:59:59"));    // yyyy-MM-ddTHH:mm:ss
        assertEquals("01/04/2023", DateUtils.getNormalisedDateString("2023/04/01"));    // yyyy/MM/dd

        //other random date checks
        assertEquals("12/12/2023", DateUtils.getNormalisedDateString("2023-12-12"));    // yyyy-MM-dd
        assertEquals("31/12/2023", DateUtils.getNormalisedDateString("2023-12-31"));    // yyyy-MM-dd
        assertEquals("01/01/2023", DateUtils.getNormalisedDateString("2023-01-01"));    // yyyy-MM-dd
        assertEquals("01/12/2023", DateUtils.getNormalisedDateString("2023-12-01"));    // yyyy-MM-dd
        assertEquals("06/09/2023", DateUtils.getNormalisedDateString("06/09/2023"));    // yyyy-MM-dd

        //test that it leaves the input string as it was if it can't match
        assertEquals("Unknown", DateUtils.getNormalisedDateString("Unknown"));
        assertEquals(" ", DateUtils.getNormalisedDateString(" "));
        assertEquals("", DateUtils.getNormalisedDateString(""));
        assertNull(DateUtils.getNormalisedDateString(null));
    }

    @Test
    public void testAgeInMonths() throws ParseException {
        checkAgeInMonths("01/01/2023", "01/01/2022", -12);
        checkAgeInMonths("01/01/2023", "01/01/2023", 0);
        checkAgeInMonths("01/01/2023", "31/01/2023", 0);
        checkAgeInMonths("01/01/2023", "01/01/2024", 12);
        checkAgeInMonths("01/01/2023", "27/04/2023", 3);
        checkAgeInMonths("01/01/2023", "01/06/2023", 5);
        checkAgeInMonths("01/01/2023", "01/07/2023", 6);
        checkAgeInMonths("01/01/2023", "02/07/2023", 6);
        checkAgeInMonths("31/01/2023", "01/07/2023", 6);
        checkAgeInMonths("01/01/2023", "01/12/2023", 11);
        checkAgeInMonths("31/01/2023", "01/12/2023", 11);
        checkAgeInMonths("01/01/2023", "01/01/2024", 12);
        checkAgeInMonths("31/01/2023", "31/01/2024", 12);
    }

    private void checkAgeInMonths(String date1, String date2, long expectedMonths) throws ParseException {
        SimpleDateFormat format = new SimpleDateFormat("dd/MM/yyyy");
        assertEquals(expectedMonths, DateUtils.calculateAgeInMonths(format.parse(date1), format.parse(date2)));
    }

}
