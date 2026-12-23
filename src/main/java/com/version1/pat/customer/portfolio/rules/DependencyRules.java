package com.version1.pat.customer.portfolio.rules;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.version1.pat.customer.Customer;
import com.version1.pat.customer.documents.Document;
import com.version1.pat.customer.portfolio.dependency.Dependency;
import com.version1.pat.customer.portfolio.dependency.DependencyRepository;
import com.version1.pat.util.AuthUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class DependencyRules {
    @Autowired
    private DependencyRepository dependencyRepository;

    void apply(Customer customer, Optional<Document> associatedDoc) {
        log.info("Inside applyInfrastructureRules service method for customer " + customer.getId());
        List<Dependency> dependencyList = new ArrayList<>();
        customer.getDependencies().forEach(dependency -> {
            dependency.touch(AuthUtils.getUserEmail(associatedDoc));
            dependencyList.add(dependency);
        });
        dependencyRepository.saveAll(dependencyList);
    }
}
