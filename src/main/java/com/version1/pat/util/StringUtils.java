package com.version1.pat.util;

import java.util.Arrays;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public abstract class StringUtils {

    public static String join(String delimiter, String... fields) {
        return Arrays.stream(fields).filter(Objects::nonNull).map(String::toString).collect(Collectors.joining(" ")).trim();
    }

    public static boolean isMajorMinorMismatch(String userProvidedNameAndVersion, String predictedMatch) {

        String userVersion = getVersionNumber(userProvidedNameAndVersion);
        String matchedVersion = getVersionNumber(predictedMatch);

        boolean userVersionIncludesMinorVersion = userVersion.matches("\\d*(\\.[1-9])+");
        boolean userVersionOnlyIncludesMajorVersion = userVersion.matches("^(\\d*(\\.0)*)|(\\d*|^\\.)$");

        boolean matchedVersionIncludesMinorVersion = matchedVersion.matches("\\d*(\\.[1-9])+");
        boolean matchedVersionOnlyIncludesMajorVersion = matchedVersion.matches("^(\\d*(\\.0)*)|(\\d*|^\\.)$");

        boolean containsDifferingVersion = org.springframework.util.StringUtils.hasText(userVersion) && org.springframework.util.StringUtils.hasText(matchedVersion) &&
            (
                (userVersionIncludesMinorVersion && matchedVersionOnlyIncludesMajorVersion) ||
                (userVersionOnlyIncludesMajorVersion && matchedVersionIncludesMinorVersion)
            );

        return containsDifferingVersion;
    }

    public static String getVersionNumber(String input) {
        String version = "";
        if(org.springframework.util.StringUtils.hasText(input)) {
            Pattern pattern = Pattern.compile("^([a-zA-Z -\\(\\)]*)(\\d*[\\.\\d]*)(.*)$");
            Matcher matcher = pattern.matcher(input);
            if (matcher.find()) {
                version = matcher.group(2);
            }
        }
        return version;
    }

    public static Boolean toBoolean(String value) {
        Boolean matchedValue = null;
        if ("Yes".equalsIgnoreCase(value) || "Y".equalsIgnoreCase(value) || "true".equalsIgnoreCase(value))
            matchedValue = true;
        else if ("No".equalsIgnoreCase(value) || "N".equalsIgnoreCase(value) || "false".equalsIgnoreCase(value))
            matchedValue = false;
        return matchedValue;
    }
}
