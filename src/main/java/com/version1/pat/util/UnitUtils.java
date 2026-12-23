package com.version1.pat.util;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.MathContext;
import java.math.RoundingMode;

import com.version1.pat.validation.ValidationConstants;
import org.springframework.util.StringUtils;

public abstract class UnitUtils {

    public static String gigabytesToMegabytes(String gigabytes) {
        String megaBytes = null;
        if (StringUtils.hasText(gigabytes) && gigabytes.matches(ValidationConstants.DECIMAL_NUMBER_PATTERN)) {
            megaBytes = new BigDecimal(1024).multiply(new BigDecimal(gigabytes)).setScale(0, RoundingMode.HALF_UP).toString();
        }
        return megaBytes;
    }

    public static String calculatePercentageUsage(String total, String actual) {
        String percentageUtilisation = null;
        if (StringUtils.hasText(total) && total.matches(ValidationConstants.DECIMAL_NUMBER_PATTERN) &&
            StringUtils.hasText(actual) && actual.matches(ValidationConstants.DECIMAL_NUMBER_PATTERN)) {
            percentageUtilisation =
                new BigDecimal(actual).divide(new BigDecimal(total), MathContext.DECIMAL128).multiply(new BigDecimal("100")).setScale(2,
                    RoundingMode.HALF_UP).toString();
        }
        return percentageUtilisation;
    }

    public static String utilisationToGigabyte(String amount, String percentage) {
        return UnitUtils.utilisationToUnit(amount, percentage, 2);
    }

    public static String utilisationToMegabyte(String amount, String percentage) {
        return UnitUtils.utilisationToUnit(amount, percentage, 0);
    }

    public static String utilisationToUnit(String amount, String percentage, int scale) {
        String actual = null;
        if (StringUtils.hasText(amount) && amount.matches(ValidationConstants.DECIMAL_NUMBER_PATTERN) &&
            StringUtils.hasText(percentage) && percentage.matches(ValidationConstants.DECIMAL_NUMBER_PATTERN)) {
            actual = new BigDecimal(amount).multiply(new BigDecimal(percentage).divide(new BigDecimal("100"), MathContext.DECIMAL128)).setScale(scale,
                RoundingMode.HALF_UP).toString();
        }
        return actual;
    }

    public static String calculateTotalCores(String numOfCpus, String cores) {
        return new BigInteger(numOfCpus).multiply(new BigInteger(cores)).toString();
    }

    public static String calculateTotalThreads(String cores, String threads) {
        return new BigInteger(threads).multiply(new BigInteger(cores)).toString();
    }
}
