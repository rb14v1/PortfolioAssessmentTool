package com.version1.pat.formatters.impl;

import com.version1.pat.customer.documents.validation.ValidationMessageService;
import com.version1.pat.customer.portfolio.Dto;
import com.version1.pat.formatters.MultiFieldFormatter;
import com.version1.pat.lookups.products.MatchedProduct;
import com.version1.pat.lookups.products.ProductsService;
import com.version1.pat.validation.annotations.ProductField;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.lang.reflect.Field;
import java.util.Optional;

@Slf4j
@Component
public class ProductFieldFormatter implements MultiFieldFormatter {

    private ProductsService productsService;
    private ValidationMessageService validationMessageService;

    @Autowired
    public ProductFieldFormatter(ProductsService productsService,
                                 ValidationMessageService validationMessageService) {
        this.productsService = productsService;
        this.validationMessageService = validationMessageService;
    }

    @Override
    public void format(Object o) {
        if (o.getClass().isAnnotationPresent(ProductField.class)) {
            try {
                ProductField productField = o.getClass().getDeclaredAnnotation(ProductField.class);
                Field nameField = o.getClass().getDeclaredField(productField.name());
                Field versionField = o.getClass().getDeclaredField(productField.version());
                nameField.setAccessible(true);
                versionField.setAccessible(true);

                String productName = (String) nameField.get(o);
                String productVersion = (String) versionField.get(o);

                Dto dto = (Dto) o;
                if (StringUtils.hasText(productName)) {
                    Optional<MatchedProduct> matchedProduct = productsService.fuzzySearch(productField.category(), productName, productVersion);
                    if (matchedProduct.isPresent()) {
                        MatchedProduct match = matchedProduct.get();
                        if (!productName.equals(match.getName())) {
                            nameField.set(o, match.getName());
                            this.validationMessageService.recordAutoCorrection(dto, nameField.getName(), productName, match.getName());
                        }
                        if (match.getVersion() != null && (productVersion == null || !match.getVersion().getVersion().equals(productVersion))) {
                            versionField.set(o, match.getVersion().getVersion());
                            this.validationMessageService.recordAutoCorrection(dto, nameField.getName(), productVersion, match.getVersion().getVersion());
                        }
                    }
                }
            } catch (Exception e) {
                log.error("format(): Error autocorrecting product: " + e.getMessage(), e);
            }
        }
    }

}
