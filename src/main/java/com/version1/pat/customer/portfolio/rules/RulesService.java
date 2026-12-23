package com.version1.pat.customer.portfolio.rules;

import java.util.List;
import java.util.Optional;

import com.version1.pat.customer.Customer;
import com.version1.pat.customer.CustomerRepository;
import com.version1.pat.customer.documents.Document;
import com.version1.pat.boot.exception.ApiException;
import com.version1.pat.customer.portfolio.RAGStatus;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class RulesService {

  @Autowired
  private CustomerRepository customerRepository;

  @Autowired
  private ApplicationRules applicationRules;

  @Autowired
  private InfrastructureRules infrastructureRules;

  @Autowired
  private ComponentRules componentRules;

  @Autowired
  private DependencyRules dependencyRules;

  public void applyRules(Long customerId, Long documentId) {
    log.info("Inside applyRules service method for customer " + customerId);
    Customer customer = customerRepository.findById(customerId).get();
    Optional<Document> associatedDoc = customer.getDocuments().stream().filter(doc -> {
      return doc.getId().equals(documentId);
    }).findFirst();
    try {
      infrastructureRules.apply(customer, associatedDoc);
      componentRules.apply(customer, associatedDoc);
      dependencyRules.apply(customer, associatedDoc);
      applicationRules.apply(customer, associatedDoc);
    } catch (Exception e) {
      log.error("Rules could not be applied for customer " + customerId, e);
      throw new ApiException("Rules could not be applied for customer " + customerId +": " + e.getMessage());
    }
  }

  public static String getEffectiveHealthRAG(List<String> healthRags) {
    log.info("Inside getEffectiveHealthRAG service method for calculating effective application health RAG value ");
    if(healthRags.stream().anyMatch(status -> RAGStatus.RED.getLabel().equals(status) ))
      return RAGStatus.RED.getLabel();
    else if(healthRags.stream().anyMatch(status -> RAGStatus.AMBER.getLabel().equals(status) ))
      return RAGStatus.AMBER.getLabel();
    else if(healthRags.stream().anyMatch(status -> RAGStatus.GREEN.getLabel().equals(status) ))
      return RAGStatus.GREEN.getLabel();
    else
      return RAGStatus.NONE.getLabel();
  }
  
}
