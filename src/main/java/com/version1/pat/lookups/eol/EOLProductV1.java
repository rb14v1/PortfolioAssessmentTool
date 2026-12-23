package com.version1.pat.lookups.eol;

import lombok.Getter;

import java.util.Date;

/**
 * https://github.com/endoflife-date/endoflife.date/blob/master/assets/openapi.yml
 * Example: https://deploy-preview-2080--endoflife-date.netlify.app/api/v1/products/opensuse/
 * https://deploy-preview-2080--endoflife-date.netlify.app/docs/api/v1/
 */

@Getter
public class EOLProductV1 {

    private String name;
    private String label;
    private String category;
    private String[] tags;
    private Links links;
    private String versionCommand;
    private Date lastModified;
    private boolean auto;
    private Cycle[] cycles;

    @Getter
    class Links {
        private String icon;
        private String html;
        private String releasePolicyLink;
    }

    @Getter
    class Cycle {
        private String name;
        private String codename;
        private String label;
        private Date date;
        private String support;
        private boolean lts;
        private Date eol;
        private boolean discontinued;
        private Date extendedSupport;
        private LatestCycle latest;
    }

    @Getter
    class LatestCycle {
        private String name;
        private Date date;
        private String link;
    }
}
