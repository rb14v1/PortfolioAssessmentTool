package com.version1.pat.validation;

public class ValidationConstants {

    public static final String REQUIRED_FIELD_MESSAGE = "This is a required field";
    public static final String DATE_PATTERN = "^$|(0[1-9]|[12][0-9]|3[01])/(0[1-9]|1[012])/(19|20)\\d\\d$";
    public static final String INVALID_DATE_MESSAGE = "Invalid date. Should be in format dd/MM/yyyy";
    public static final String WHOLE_NUMBER_PATTERN = "^$|\\d+$";
    public static final String INVALID_WHOLE_NUMBER_MESSAGE = "Invalid whole number entered";
    public static final String DECIMAL_NUMBER_PATTERN = "^$|\\d*(\\.\\d{0,2})?$";
    public static final String INVALID_DECIMAL_NUMBER_MESSAGE = "Invalid decimal number entered";
    public static final String V1_REF_PATTERN = "^[ACID]\\d+$";
    public static final String INVALID_APP_V1_REF_MESSAGE = "Invalid V1 Reference. Must match format A1, A2, I1, I2, " +
        "C1, C2 or D1, D2 etc.";
    public static final String DERIVED_FIELD_MESSAGE = "Derived (System Calculated) fields cannot be set externally.";
    public static final String NOT_EMPTY_PATTERN = "^(.)*$";
    public static final String INVALID_BOOLEAN_MESSAGE = "Invalid boolean value. Values accepted are true, false or empty.";
    public static final String BOOLEAN_PATTERN = "^$|true|false$";
    public static final String INVALID_CONFIG_VALUE = "Unrecognised value entered for config list field '%s'";

}
