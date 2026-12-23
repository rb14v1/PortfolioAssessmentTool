package com.version1.pat.lookups.eol;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.extern.slf4j.Slf4j;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

@Getter
@Setter
@ToString
public class EOLProduct {

    private String code;
    private List<ProductCycle> cycles;

    public EOLProduct(String code) {
        this.code = code;
    }

    @Getter
    @Setter
    @ToString
    @Slf4j
    public static class ProductCycle {
        private String cycle;
        private Date releaseDate;
        private String support;
        private String eol;
        private String latest;
        private Date latestReleaseDate;
        private String lts;
        private String buildID;
        private String extendedSupport;
        private String releaseLabel;
        private String link;
        private String codename;
        private String technicalGuidance;

        public Date getEolDate() {
            Date eolDate = null;
            try {
                eolDate = new SimpleDateFormat("yyyy-MM-dd").parse(eol);
            } catch (Exception e) {
                //log.error("The eol property is sometimes a boolean! Exception parsing EOL date for cycle : " + this.toString() + ": "  + e.getMessage(), e);
            }
            return eolDate;
        }
    }
}

