package com.version1.pat.util;

import org.springframework.http.MediaType;

import java.nio.charset.StandardCharsets;

public class TestConstants {

    public static final MediaType APPLICATION_XML_UTF8 = new MediaType(MediaType.APPLICATION_XML.getType(), MediaType.APPLICATION_XML.getSubtype(), StandardCharsets.UTF_8);
    public static final MediaType APPLICATION_JSON_UTF8 = new MediaType(MediaType.APPLICATION_JSON.getType(), MediaType.APPLICATION_JSON.getSubtype(), StandardCharsets.UTF_8);

}
