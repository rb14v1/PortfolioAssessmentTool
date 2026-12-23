package com.version1.pat.lookups.eol;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.version1.pat.util.HttpClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.net.URL;

@Service
@Slf4j
public class EndOfLifeHttpClient extends HttpClient {

    private static final String apiUrl = "https://endoflife.date/api/%s.json";

    @Autowired
    public EndOfLifeHttpClient(RestTemplate restTemplate, ObjectMapper objectMapper) {
        super.restTemplate = restTemplate;
        super.objectMapper = objectMapper;
    }

    @Cacheable("product")
    public EOLProduct getProduct(String productCode) {
        EOLProduct EOLProduct = new EOLProduct(productCode);
        try {
            log.info("Get EOL info for EOLProduct " + productCode);
            URL eolSite = new URL(String.format(apiUrl, productCode));
            EOLProduct.setCycles(objectMapper.readValue(eolSite, new TypeReference<>() {
            }));
        } catch (Exception e) {
            log.error("Exception calling EOL site for EOLProduct " + productCode + ", error = " + e.getMessage());
        }
        return EOLProduct;
    }

}
