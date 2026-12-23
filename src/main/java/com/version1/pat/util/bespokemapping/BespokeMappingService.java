package com.version1.pat.util.bespokemapping;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class BespokeMappingService {

    @Autowired
    private BespokeMappingHttpClient httpClient;

    public String getBespokeMappingSchema() {
        log.info("Inside getBespokeMappingSchema() to fetch schema details used in mapping function ");
        String token = httpClient.getToken();
        return httpClient.getSchemaDetails(token);
    }
}
