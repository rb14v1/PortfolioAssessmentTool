package com.version1.pat.customer.portfolio.rules;

import com.version1.pat.customer.Customer;
import com.version1.pat.customer.documents.Document;
import com.version1.pat.customer.portfolio.infrastructure.Infrastructure;
import com.version1.pat.customer.portfolio.infrastructure.InfrastructureRepository;
import com.version1.pat.lookups.products.MatchedProduct;
import com.version1.pat.lookups.products.Product;
import com.version1.pat.lookups.products.ProductCategory;
import com.version1.pat.lookups.products.ProductsService;
import com.version1.pat.util.AuthUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@Slf4j
class InfrastructureRules {

    @Autowired
    private InfrastructureRepository infrastructureRepository;

    @Autowired
    private ProductsService productsService;

    void apply(Customer customer, Optional<Document> associatedDoc) {
        log.info("Inside applyInfrastructureRules service method for customer " + customer.getId());
        List<Infrastructure> infrastructureList = new ArrayList<>();
        customer.getInfrastructures().forEach(infrastructure -> {
            setMigrationPatternDerived(infrastructure);
            setOSRules(infrastructure);
            infrastructure.touch(AuthUtils.getUserEmail(associatedDoc));
            infrastructureList.add(infrastructure);
        });
        infrastructureRepository.saveAll(infrastructureList);
    }

    void setMigrationPatternDerived(Infrastructure infrastructure) {
        var cloudReadiness = Optional.ofNullable(infrastructure.getCloudReadiness());
        cloudReadiness.ifPresentOrElse(s -> {
            if (s.equalsIgnoreCase("Ready")) {
                infrastructure.setMigrationPatternDerived(MigrationPatternType.REHOST.getType());
            } else if (s.equalsIgnoreCase("Ready With Conditions")) {
                infrastructure.setMigrationPatternDerived(MigrationPatternType.REPLATFORM.getType());
            } else {
                infrastructure.setMigrationPatternDerived(MigrationPatternType.UNKNOWN.getType());
            }
        }, () -> {infrastructure.setMigrationPatternDerived(MigrationPatternType.UNKNOWN.getType());});
    }

    protected void setOSRules(Infrastructure infrastructure) {
        getOSVersion(infrastructure).ifPresent(osVersion -> {
            infrastructure.setHealthRAGDerived(osVersion.getSupportStatusRAG().getLabel());
            infrastructure.setEndOfSupportDate(osVersion.getEndOfSupportDate());
            infrastructure.setSupportStatus(osVersion.getSupportStatus().getLabel());
        });
    }

    private Optional<Product.Version> getOSVersion(Infrastructure infrastructure) {
        Optional<Product.Version> osVersion = Optional.empty();
        if (StringUtils.hasText(infrastructure.getOperatingSystem())) {
            var infraOs = infrastructure.getOperatingSystem();
            var infraOsVersion = Optional.ofNullable(infrastructure.getOperatingSystemVersion()).orElse("");
            Optional<MatchedProduct> os = productsService.fuzzySearch(ProductCategory.OS, infraOs, infraOsVersion);
            if (os.isPresent() && os.get().getVersion() != null)
                osVersion = Optional.of(os.get().getVersion());
        }
        return osVersion;
    }

}
