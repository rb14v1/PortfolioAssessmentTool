package com.version1.pat.boot.config;

import com.version1.pat.util.DateUtils;
import org.modelmapper.AbstractConverter;
import org.modelmapper.ModelMapper;
import org.modelmapper.convention.MatchingStrategies;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Date;

@Configuration
public class ModelMapperConfig {

  @Bean
  public ModelMapper modelMapper() {
    ModelMapper modelMapper = new ModelMapper();
    modelMapper.getConfiguration().setMatchingStrategy(MatchingStrategies.STRICT);
    modelMapper.getConfiguration().setSkipNullEnabled(true);

    modelMapper.addConverter(new AbstractConverter<String, Date>() {
      protected Date convert(String source) {
        return DateUtils.stringToDate(source);
      }
    });

    modelMapper.addConverter(new AbstractConverter<Date, String>() {
      protected String convert(Date source) {
        return DateUtils.dateToString(source);
      }
    });

    return modelMapper;
  }

}
