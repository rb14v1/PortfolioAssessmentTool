package com.version1.pat.lookups.products;

import org.junit.jupiter.api.Test;

import java.text.SimpleDateFormat;
import java.util.Calendar;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class ProductTest {

    public static Product.MinorVersion inSupportVersion() {
        try {
            Product.MajorVersion majorVersion = Product.MajorVersion.builder().version("7").endOfSupportDate(new SimpleDateFormat("dd/MM/yyyy").parse("01/01/2030")).build();
            return Product.MinorVersion.builder().version("7.1").parent(majorVersion).build();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static Product.MinorVersion extendedSupportVersion() {
        try {
            Calendar sixMonthsFromNow = Calendar.getInstance();
            sixMonthsFromNow.add(Calendar.MONTH, 6);
            Product.MajorVersion majorVersion = Product.MajorVersion.builder().version("6").endOfSupportDate(sixMonthsFromNow.getTime()).build();
            return Product.MinorVersion.builder().version("6.1").parent(majorVersion).build();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static Product.MinorVersion outOfSupportVersion() {
        try {
            Product.MajorVersion majorVersion = Product.MajorVersion.builder().version("5").endOfSupportDate(new SimpleDateFormat("dd/MM/yyyy").parse("01/01/2020")).build();
            return Product.MinorVersion.builder().version("5.1").parent(majorVersion).build();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    public void test_getSupportStatusRAG() {
        assertEquals("Green", inSupportVersion().getSupportStatusRAG().getLabel());
        assertEquals("Amber", extendedSupportVersion().getSupportStatusRAG().getLabel());
        assertEquals("Red", outOfSupportVersion().getSupportStatusRAG().getLabel());
    }

    @Test
    public void test_getSupportStatus() {
        assertEquals("Mainstream", inSupportVersion().getSupportStatus().getLabel());
        assertEquals("Extended", extendedSupportVersion().getSupportStatus().getLabel());
        assertEquals("Out Of Support", outOfSupportVersion().getSupportStatus().getLabel());
    }
}
