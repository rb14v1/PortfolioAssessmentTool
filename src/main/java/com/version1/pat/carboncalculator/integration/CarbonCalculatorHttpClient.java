package com.version1.pat.carboncalculator.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.version1.pat.carboncalculator.integration.model.response.AggregatedEmissionProjections;
import com.version1.pat.carboncalculator.integration.model.response.AggregatedEmissions;
import com.version1.pat.util.HttpClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Objects;

@Service
public class CarbonCalculatorHttpClient extends HttpClient {

    @Autowired
    public CarbonCalculatorHttpClient(RestTemplate restTemplate, ObjectMapper objectMapper) {
        super.restTemplate = restTemplate;
        super.objectMapper = objectMapper;
    }

    public AggregatedEmissions getEmissions(UriComponentsBuilder builder) {
        return Objects.requireNonNull(
                restTemplate.getForObject(builder.build().toUri(), AggregatedEmissions[].class))[0];
    }

    public AggregatedEmissionProjections[] getProjections(UriComponentsBuilder builder) {
        return restTemplate.getForObject(builder.build().toUri(), AggregatedEmissionProjections[].class);
    }
}
