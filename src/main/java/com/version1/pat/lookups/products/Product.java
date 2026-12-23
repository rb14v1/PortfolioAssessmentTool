package com.version1.pat.lookups.products;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.version1.pat.customer.portfolio.RAGStatus;
import com.version1.pat.customer.portfolio.infrastructure.ProductSupportStatus;
import lombok.*;
import lombok.experimental.SuperBuilder;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.version1.pat.util.DateUtils.DATE_FORMAT;
import static com.version1.pat.util.DateUtils.calculateAgeInMonths;
import static com.version1.pat.util.StreamUtils.getStream;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ToString
@Slf4j
public class Product {

    public static final int MIN_MONTHS_TO_QUALIFY_AS_MAINSTREAM_SUPPORT = 12;

    @ToString.Exclude
    private String versionsLink;
    private String name;
    private String code;
    private List<MajorVersion> versions = new ArrayList<>();

    @JsonIgnore
    public List<String> getVersionList() {
        List<String> versionList = new ArrayList<>();
        getVersions().stream()
                .map(osVersion -> versionList.addAll(osVersion.getVersions()))
                .collect(Collectors.toList());
        return versionList;
    }

    @SuperBuilder
    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MajorVersion extends Version {
        private List<MinorVersion> minorVersions = new ArrayList<>();

        @JsonIgnore
        public List<String> getVersions() {
            return Stream.concat(Stream.of(getVersion()), getStream(minorVersions).map(MinorVersion::getVersion)).collect(Collectors.toList());
        }

        @JsonIgnore
        public Stream<MinorVersion> getMatchingVersion(String version) {
            return minorVersions.stream().filter(ver -> ver.getVersion().equals(version));
        }
    }

    @SuperBuilder
    @Getter
    @Setter
    @ToString
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MinorVersion extends Version {
        @ToString.Exclude
        @JsonIgnore
        private MajorVersion parent;

        @JsonFormat(pattern = DATE_FORMAT)
        public Date getEndOfSupportDate() {
            return super.getEndOfSupportDate() != null ? super.getEndOfSupportDate() : parent.getEndOfSupportDate();
        }

        public RAGStatus getSupportStatusRAG() {
            return super.getSupportStatusRAG() != RAGStatus.NONE ? super.getSupportStatusRAG() : parent.getSupportStatusRAG();
        }

        public ProductSupportStatus getSupportStatus() {
            return super.getSupportStatus() != ProductSupportStatus.NONE ? super.getSupportStatus() : parent.getSupportStatus();
        }
    }

    @Getter
    @Setter
    @ToString
    @NoArgsConstructor
    @AllArgsConstructor
    @SuperBuilder
    public abstract static class Version {
        private String version;
        @JsonFormat(pattern = DATE_FORMAT)
        private Date endOfSupportDate;

        public RAGStatus getSupportStatusRAG() {
            RAGStatus rag = RAGStatus.NONE;
            if(endOfSupportDate != null) {
                long ageInMonths = calculateAgeInMonths(endOfSupportDate);
                if(ageInMonths < 0) {
                    rag = RAGStatus.RED;
                }
                else if(ageInMonths < MIN_MONTHS_TO_QUALIFY_AS_MAINSTREAM_SUPPORT) {
                    rag = RAGStatus.AMBER;
                }
                else if (ageInMonths >= MIN_MONTHS_TO_QUALIFY_AS_MAINSTREAM_SUPPORT) {
                    rag = RAGStatus.GREEN;
                }
            }
            return rag;
        }

        public ProductSupportStatus getSupportStatus() {
            ProductSupportStatus supportStatus = ProductSupportStatus.NONE;
            switch(getSupportStatusRAG()) {
                case RED:
                    supportStatus = ProductSupportStatus.OUT_OF_SUPPORT;
                    break;
                case AMBER:
                    supportStatus = ProductSupportStatus.EXTENDED;
                    break;
                case GREEN:
                    supportStatus = ProductSupportStatus.MAINSTREAM;
                    break;
            }
            return supportStatus;
        }
    }
}

