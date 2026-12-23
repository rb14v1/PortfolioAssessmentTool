package com.version1.pat.lookups.products;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.version1.pat.boot.exception.ApiException;
import com.version1.pat.lookups.eol.EOLProduct;
import com.version1.pat.lookups.eol.EndOfLifeHttpClient;
import com.version1.pat.util.StreamUtils;
import lombok.extern.slf4j.Slf4j;
import me.xdrop.fuzzywuzzy.FuzzySearch;
import me.xdrop.fuzzywuzzy.model.ExtractedResult;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.version1.pat.util.StringUtils.isMajorMinorMismatch;

@Service
@Slf4j
public class ProductsService {

    @Autowired
    private EndOfLifeHttpClient endOfLifeHttpClient;
    @Autowired
    private ProductsService _self; //needed to access cache
    @Autowired
    private ModelMapper mapper;

    @Cacheable("fullProductList")
    public List<Product> getAllProducts() {
        return Arrays.stream(ProductCategory.values()).flatMap(category -> getProductList(category).stream()).collect(Collectors.toList());
    }

    @Cacheable("productListForCategory")
    public List<Product> getProductList(ProductCategory category) {
        List<Product> productList = new ArrayList<>();
        try {
            productList = _self.getSupportedProducts(category);
            for (Product product : productList) {
                try {
                    Resource configFile = new ClassPathResource("lookups/" + category.getResourceFolderName() + "/" + product.getCode() + ".json");
                    Product productConfig = new ObjectMapper().readValue(configFile.getURL(), new TypeReference<>() {
                    });
                    mapper.map(productConfig, product);
                } catch (Exception e) {
                    //not all Product' have a config
                    //log.warn("Exception in getProductList(): " + e.getMessage(), e);
                }

                EOLProduct EOLProduct = endOfLifeHttpClient.getProduct(product.getCode());
                if (EOLProduct.getCycles() != null) {
                    EOLProduct.getCycles().stream().forEach(cycle -> {
                        Optional<Product.MajorVersion> matchingVersion = product.getVersions().stream().filter(ver -> ver.getVersion().equals(cycle.getCycle())).findFirst();
                        if (matchingVersion.isPresent())
                            matchingVersion.get().setEndOfSupportDate(cycle.getEolDate());
                        else
                            product.getVersions().add(Product.MajorVersion.builder().version(cycle.getCycle()).endOfSupportDate(cycle.getEolDate()).build());
                    });
                }

                product.getVersions().stream().forEach(version -> {
                    StreamUtils.getStream(version.getMinorVersions()).forEach(minor -> {
                        minor.setParent(version);
                    });
                });
            }
        } catch (Exception e) {
            log.error("Exception in getProductList(): " + e.getMessage(), e);
            throw new ApiException("Exception in getProductList(): " + e.getMessage());
        }

        log.info("Returning Product List : " + productList);
        return productList;
    }

    @Cacheable("supportedProductList")
    public List<Product> getSupportedProducts(ProductCategory category) {
        log.info("Entered getSupportedProducts for category " + category);
        List<Product> productList;
        try {
            Resource productListFile = new ClassPathResource("lookups/" + category.getResourceFolderName() + "/" + category.getProductListFileName());
            productList = new ObjectMapper().readValue(productListFile.getURL(), new TypeReference<>() {
            });
            log.info("Found product list: " + productList);
        } catch (Exception e) {
            log.error("Exception retrieving product list: " + e.getMessage(), e);
            throw new ApiException("Exception retrieving product list: " + e.getMessage());
        }
        return productList;
    }

    @Cacheable("fuzzyOSMatch")
    public Optional<MatchedProduct> fuzzySearch(ProductCategory category, String productName, String productVersion) {
        Optional<MatchedProduct> matchedProduct = Optional.empty();
        if (StringUtils.hasText(productName)) {
            String userProvidedNameAndVersion = productName + " " + Objects.toString(productVersion, "");

            switch (category) {
                case OS:
                    //change RHEL 7.x to RHEL 7 and remove 32 bit or 64 bit
                    userProvidedNameAndVersion = stripWildcardMinorVersion(userProvidedNameAndVersion);
                    userProvidedNameAndVersion = stripProcessorArchitecture(userProvidedNameAndVersion);
                    break;
                case DB:
                    userProvidedNameAndVersion = stripWildcardMinorVersion(userProvidedNameAndVersion);
                    break;
            }

            List<Product> productList = _self.getProductList(category);
            List<String> productNames = productList.stream().flatMap(productConfig -> Stream.of(productConfig.getName(), productConfig.getCode())).collect(Collectors.toList());
            ExtractedResult fuzzyMatchResult = FuzzySearch.extractOne(userProvidedNameAndVersion, productNames);
            if (fuzzyMatchResult.getScore() > category.getFuzzyMatchThreshold()) {
                Product product = productList.stream().filter(product1 ->
                        product1.getName().equals(fuzzyMatchResult.getString()) || product1.getCode().equals(fuzzyMatchResult.getString())).findFirst().get();
                log.debug("Found matching product: " + product);

                matchedProduct = Optional.of(MatchedProduct.builder().
                        name(product.getName()).code(product.getCode()).
                        build());

                String versionString = userProvidedNameAndVersion.replaceFirst("[a-zA-Z ]*", "");
                List<String> versionsList = product.getVersionList();
                if (!versionsList.isEmpty()) {
                    ExtractedResult matchingVersionResult = FuzzySearch.extractOne(versionString, versionsList);
                    if (matchingVersionResult.getScore() > category.getFuzzyMatchThreshold()) {
                        final String matchingVersion = matchingVersionResult.getString();
                        if (!isMajorMinorMismatch(userProvidedNameAndVersion, matchingVersion))
                            matchedProduct.get().setVersion(getMatchingVersion(product, matchingVersion));
                    }
                }
            }
        }
        return matchedProduct;
    }

    private Product.Version getMatchingVersion(Product product, String version) {
        Product.Version matchingVersion = null;
        for (Product.MajorVersion majorVersion : product.getVersions()) {
            if (majorVersion.getVersion().equals(version)) {
                matchingVersion = new Product.MajorVersion();
                mapper.map(majorVersion, matchingVersion);
                ((Product.MajorVersion) matchingVersion).setMinorVersions(null);
            } else {
                if (majorVersion.getMinorVersions() != null)
                    for (Product.MinorVersion minorVersion : majorVersion.getMinorVersions()) {
                        if (minorVersion.getVersion().equals(version)) {
                            matchingVersion = minorVersion;
                        }
                    }
            }
        }
        return matchingVersion;
    }

    private String stripWildcardMinorVersion(String productVersion) {
        return productVersion.replaceAll("\\.[xX]", "");
    }

    private String stripProcessorArchitecture(String osVersion) {
        return osVersion.replaceAll("[(]?(32|64)[ -]?bit[)]?", "");
    }
}
