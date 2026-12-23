package com.version1.pat.lookups.products;

import lombok.Getter;

@Getter
public enum ProductCategory {

    OS("os", "_os_list.json", 12, 50),
    DB("db", "_db_list.json", 12, 50),
    TECH("tech", "_tech_list.json", 12, 50);

    private Integer minMonthsToQualifyAsMainstream;
    private String resourceFolderName;
    private String productListFileName;
    private Integer fuzzyMatchThreshold;

    private ProductCategory(String resourceFolderName, String productListFileName, Integer minMonthsToQualifyAsMainstream, Integer fuzzyMatchThreshold) {
        this.resourceFolderName = resourceFolderName;
        this.productListFileName = productListFileName;
        this.minMonthsToQualifyAsMainstream = minMonthsToQualifyAsMainstream;
        this.fuzzyMatchThreshold = fuzzyMatchThreshold;
    }

}
