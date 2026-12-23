package com.version1.pat;

import com.microsoft.applicationinsights.attach.ApplicationInsights;
import org.apache.poi.util.IOUtils;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class PATApplication {

  public static void main(String[] args) {
    ApplicationInsights.attach();
    IOUtils.setByteArrayMaxOverride(Integer.MAX_VALUE);
    SpringApplication.run(PATApplication.class, args);
  }
}