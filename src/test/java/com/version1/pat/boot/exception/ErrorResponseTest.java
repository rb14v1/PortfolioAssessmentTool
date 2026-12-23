package com.version1.pat.boot.exception;

import com.version1.pat.util.DateUtils;
import org.junit.jupiter.api.Test;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ErrorResponseTest {

    @Test
    void testGetTimestampFormatted() throws ParseException {

        ErrorResponse errorResponse = new ErrorResponse(new Date(), "test", "test data");
        Date testDate = DateUtils.stringToDate("25/01/2022");
        errorResponse.setTimestamp(testDate);
        errorResponse.setDetails("Update Details");
        errorResponse.setMessage("Error Message Test");
        String test = DateUtils.dateToString(errorResponse.getTimestamp());

        assertEquals("25/01/2022", DateUtils.dateToString(errorResponse.getTimestamp()));
        assertEquals("Update Details", errorResponse.getDetails());
        assertEquals("Error Message Test", errorResponse.getMessage());
        assertEquals("25/01/2022", test);
    }
}