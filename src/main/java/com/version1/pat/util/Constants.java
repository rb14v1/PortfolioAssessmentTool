package com.version1.pat.util;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;

@Configuration
@PropertySource(value = "classpath:application.properties")
public class Constants {

    public static final String EMISSIONS_REGISTRATION = "emissions/clients/registration";
    public static final String EMISSIONS_CALCULATIONS = "emissions/calculations";
    public static final String EMISSIONS_CLIENTS = "emissions/clients/";
    public static final String CALCULATIONS = "/calculations";
    public static final String CALCULATIONS_FORWARD = "/calculations/";
    public static final String PROJECTIONS = "/projections";
    public static final int HOURS_PER_DAY = 24;
    public static final int MBS_IN_GB = 1024;
}
