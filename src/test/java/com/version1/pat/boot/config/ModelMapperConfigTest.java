package com.version1.pat.boot.config;

import com.version1.pat.customer.portfolio.application.Application;
import com.version1.pat.customer.portfolio.application.ApplicationDto;
import com.version1.pat.util.DateUtils;
import org.junit.jupiter.api.Test;
import org.modelmapper.ModelMapper;
import org.modelmapper.convention.MatchingStrategies;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ModelMapperConfigTest {

    @Test
    public void testModelMapper() {
        ModelMapperConfig modelMapperConfig = new ModelMapperConfig();
        ModelMapper modelMapperTestObj = modelMapperConfig.modelMapper();

        assertEquals(MatchingStrategies.STRICT, modelMapperTestObj.getConfiguration().getMatchingStrategy());
        assertTrue(modelMapperTestObj.getConfiguration().isSkipNullEnabled());
    }

    @Test
    public void testStringToDate() {
        ApplicationDto dto = new ApplicationDto();
        dto.setEndOfLifeDate("30/04/2023");

        Application application = new Application();

        ModelMapper mapper = new ModelMapperConfig().modelMapper();

        mapper.map(dto, application);

        Calendar cal = Calendar.getInstance();
        cal.setTime(application.getEndOfLifeDate());

        assertEquals("30/04/2023", new SimpleDateFormat("dd/MM/yyyy").format(application.getEndOfLifeDate()));
        assertEquals(30, cal.get(Calendar.DATE));
        assertEquals(3, cal.get(Calendar.MONTH)); // zero based indexing for calendar month
        assertEquals(2023, cal.get(Calendar.YEAR));
    }

    @Test
    public void testDateToString() throws ParseException {
        Application application = new Application();
        application.setInfrastructures(new HashSet<>());
        application.setComponents(new HashSet<>());
        application.setDependencies(new HashSet<>());
        application.setEndOfLifeDate(DateUtils.stringToDate("31/01/2023"));
        ApplicationDto dto = new ApplicationDto();
        ModelMapper mapper = new ModelMapperConfig().modelMapper();
        mapper.map(application, dto);
        assertEquals("31/01/2023", dto.getEndOfLifeDate());
    }
}