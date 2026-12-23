package com.version1.pat.util.bespokemapping;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.version1.pat.util.HttpClient;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

@Service
@Slf4j
public class BespokeMappingHttpClient extends HttpClient {

    @Autowired
    public BespokeMappingHttpClient(RestTemplate restTemplate, ObjectMapper objectMapper) {
        super.restTemplate = restTemplate;
        super.objectMapper = objectMapper;
    }

    @Value("${spring.cloud.azure.active-directory.credential.client-id}")
    private String clientId;

    @Value("${bespoke.function.client.secret}")
    private String clientSecret;

    @Value("${bespoke.function.client.scope}")
    private String clientScope;

    @Value("${bespoke.function.client.token.url}")
    private String clientTokenUrl;

    @Value("${bespoke.function.url}")
    private String bespokeMappingSchemaUrl;


    protected String getToken() {
        log.info("Inside getToken() function for fetching access token required for making bespoke mapping function API call");
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        MultiValueMap<String, String> requestBody = new LinkedMultiValueMap<>();
        requestBody.add("grant_type", "client_credentials");
        requestBody.add("client_id", clientId);
        requestBody.add("client_secret", clientSecret);
        requestBody.add("scope", clientScope);
        HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<MultiValueMap<String, String>>(requestBody, headers);
        ResponseEntity<String> response = restTemplate.postForEntity(clientTokenUrl, request, String.class);
        JSONObject outputJson = new JSONObject(response.getBody());
        String accessToken = (String) outputJson.get("access_token");
        return accessToken;
    }

    public String getSchemaDetails(String token) {
        log.info("Inside getBespokeMappingSchema() function to make API call to bespoke mapping function");
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization","Bearer "+token);
        HttpEntity <String> request = new HttpEntity<String>(headers);
        ResponseEntity <String> response =  restTemplate.exchange(bespokeMappingSchemaUrl, HttpMethod.GET,request,String.class);
        return response.getBody();
    }
}
