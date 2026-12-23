package com.version1.pat.formatters;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.version1.pat.boot.config.ModelMapperConfig;
import com.version1.pat.formatters.impl.DerivedFieldFormatter;
import com.version1.pat.customer.portfolio.application.Application;
import com.version1.pat.customer.portfolio.application.ApplicationDto;
import org.junit.jupiter.api.Test;
import org.modelmapper.ModelMapper;
import org.modelmapper.convention.MatchingStrategies;

public class DerivedFieldFormatterTest {

    @Test
    public void testValueIsSetToNull() throws NoSuchFieldException {
        ApplicationDto dto = new ApplicationDto();
        dto.setBusinessBenefitDerived("High");

        new DerivedFieldFormatter().format( Arrays.stream(dto.getClass().getDeclaredFields()).filter(field -> {return field.getName().equals(
            "businessBenefitDerived");}).findFirst().get()
            , dto);

        assertNull(dto.getBusinessBenefitDerived());

        dto.setBusinessBenefitDerived(null);

        new DerivedFieldFormatter().format( Arrays.stream(dto.getClass().getDeclaredFields()).filter(field -> {return field.getName().equals(
                "businessBenefitDerived");}).findFirst().get()
            , dto);

        assertNull(dto.getBusinessBenefitDerived());

        ModelMapper modelMapper = new ModelMapperConfig().modelMapper();
        modelMapper.getConfiguration().setMatchingStrategy(MatchingStrategies.STRICT);
        modelMapper.getConfiguration().setSkipNullEnabled(true);

        Application app = new Application();
        app.setBusinessBenefitDerived("High");
        dto.setBusinessBenefit("Low");

        assertNull(dto.getBusinessBenefitDerived());
        assertEquals("Low", dto.getBusinessBenefit());
        assertNull(app.getBusinessBenefit());
        assertEquals("High", app.getBusinessBenefitDerived());

        modelMapper.map(dto, app);
        
        assertNull(dto.getBusinessBenefitDerived());
        assertEquals("High", app.getBusinessBenefitDerived());
        assertEquals("Low", app.getBusinessBenefit());

    }
}
