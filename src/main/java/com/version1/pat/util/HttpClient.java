package com.version1.pat.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.json.JSONObject;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

public abstract class HttpClient {

    protected RestTemplate restTemplate;
    protected ObjectMapper objectMapper;

    public ResponseEntity get(String url) {
        return restTemplate.getForEntity(url, String.class);
    }

    public <T> T get(UriComponentsBuilder builder, Class<T> obj) {
        return restTemplate.getForObject(builder.build().toUri(), obj);
    }

    public <T, P> T post(UriComponentsBuilder builder, HttpEntity<P> entity, Class<T> response) {
        return restTemplate.postForObject(builder.build().toUri(), entity, response);
    }

    public String getToken(String clientId, String clientSecret, String clientScope, String clientTokenUrl) {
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
        return (String) outputJson.get("access_token");
    }
}
