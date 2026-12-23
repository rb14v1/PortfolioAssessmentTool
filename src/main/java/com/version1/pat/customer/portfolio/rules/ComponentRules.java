package com.version1.pat.customer.portfolio.rules;

import com.version1.pat.customer.Customer;
import com.version1.pat.customer.documents.Document;
import com.version1.pat.customer.portfolio.RAGStatus;
import com.version1.pat.customer.portfolio.component.Component;
import com.version1.pat.customer.portfolio.component.ComponentRepository;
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
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import static org.apache.commons.collections4.CollectionUtils.emptyIfNull;

@Service
@Slf4j
public class ComponentRules {
    @Autowired
    private ComponentRepository componentRepository;

    @Autowired
    private ProductsService productsService;

    void apply(Customer customer, Optional<Document> associatedDoc) {
        log.info("Inside applyComponentRules service method for customer " + customer.getId());
        List<Component> componentList = new ArrayList<>();
        customer.getComponents().forEach(component -> {
            setMigrationPatternDerived(component);
            setDatabaseRules(component);
            component.touch(AuthUtils.getUserEmail(associatedDoc));
            componentList.add(component);
        });
        componentRepository.saveAll(componentList);
    }

    void setMigrationPatternDerived(Component component) {
        List<String> derivedMigrationPatterns = new ArrayList<>();
        derivedMigrationPatterns.addAll(emptyIfNull(component.getInfrastructures()).stream()
                .map(infraComp -> infraComp.getInfrastructure().getMigrationPatternDerived())
                .collect(Collectors.toList()));
        if (derivedMigrationPatterns.stream().anyMatch(s -> s == null || s.equalsIgnoreCase(MigrationPatternType.UNKNOWN.getType())))
            component.setMigrationPatternDerived(MigrationPatternType.UNKNOWN.getType());
        else if (derivedMigrationPatterns.stream().anyMatch(s -> s.equalsIgnoreCase(MigrationPatternType.REPLATFORM.getType())))
            component.setMigrationPatternDerived(MigrationPatternType.REPLATFORM.getType());
        else if (derivedMigrationPatterns.stream().anyMatch(s -> s.equalsIgnoreCase(MigrationPatternType.REHOST.getType())))
            component.setMigrationPatternDerived(MigrationPatternType.REHOST.getType());
        else
            component.setMigrationPatternDerived(MigrationPatternType.UNKNOWN.getType());
    }

    protected void setDatabaseRules(Component component) {
        getDBVersion(component).ifPresent(dbVersion -> {
            setHealthRAGDerivedRule(component, dbVersion.getSupportStatusRAG().getLabel());
            component.setEndOfSupportDate(dbVersion.getEndOfSupportDate());
            component.setSupportStatusDerived(dbVersion.getSupportStatus().getLabel());
        });
    }

    protected void setHealthRAGDerivedRule(Component component, String label) {
        List<String> healthRags = new ArrayList<>();
        healthRags.addAll(
                emptyIfNull(component.getInfrastructures()).stream()
                        .map(infraComp -> infraComp.getInfrastructure().getHealthRAGDerived())
                        .collect(Collectors.toList()));
        healthRags.add(label);
        if(healthRags.stream().anyMatch(status -> RAGStatus.RED.getLabel().equals(status) ))
            component.setHealthRAGDerived(RAGStatus.RED.getLabel());
        else if(healthRags.stream().anyMatch(status -> RAGStatus.AMBER.getLabel().equals(status) ))
            component.setHealthRAGDerived(RAGStatus.AMBER.getLabel());
        else if(healthRags.stream().anyMatch(status -> RAGStatus.GREEN.getLabel().equals(status) ))
            component.setHealthRAGDerived(RAGStatus.GREEN.getLabel());
        else
            component.setHealthRAGDerived(RAGStatus.NONE.getLabel());
    }

    private Optional<Product.Version> getDBVersion(Component component) {
        Optional<Product.Version> matchedVersion = Optional.empty();
        if (StringUtils.hasText(component.getIsvName())) {
            var dbName = component.getIsvName();
            var dbVersion = Optional.ofNullable(component.getVersion()).orElse("");
            Optional<MatchedProduct> db = productsService.fuzzySearch(ProductCategory.DB, dbName, dbVersion);
            if (db.isPresent() && db.get().getVersion() != null) matchedVersion = Optional.of(db.get().getVersion());
        }
        return matchedVersion;
    }
}
