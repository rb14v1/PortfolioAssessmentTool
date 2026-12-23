package com.version1.pat.customer.portfolio.rules;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.stream.Collectors;

import static org.apache.commons.collections4.CollectionUtils.emptyIfNull;

import com.google.common.base.Strings;
import com.version1.pat.customer.Customer;
import com.version1.pat.customer.config.CustomerConfig;
import com.version1.pat.customer.documents.Document;
import com.version1.pat.customer.portfolio.application.Application;
import com.version1.pat.customer.portfolio.application.ApplicationRepository;
import com.version1.pat.customer.portfolio.application.technology.Technology;
import com.version1.pat.customer.portfolio.link_tables.appcomp.AppCompRepository;
import com.version1.pat.lookups.products.MatchedProduct;
import com.version1.pat.lookups.products.Product;
import com.version1.pat.lookups.products.ProductCategory;
import com.version1.pat.lookups.products.ProductsService;
import com.version1.pat.util.AuthUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
@Slf4j
public class ApplicationRules {
  @Autowired
  private AppCompRepository appCompRepository;

  @Autowired
  private ApplicationRepository applicationRepository;

  @Autowired
  private ProductsService productsService;

  @Autowired
  private RulesService rulesService;


  public void apply(Customer customer, Optional<Document> associatedDoc) {
    log.info(
        "Inside applicationRules service method for applying application rules for customer "
            + customer.getId());

    var appConfigs = new AppConfigs(customer);
    List<Application> applicationList = new ArrayList<>();
    customer.getApplications().stream().forEach(application -> {
      setUserRanking(application, appConfigs);
      setVmRanking(application, appConfigs);
      setDerivedEffort(application, appConfigs);
      setBusinessBenefit(application, appConfigs);
      setTechnologyHealthRag(application);
      setHealthRag(application);
      setMigrationPatternDerived(application);
      application.touch(AuthUtils.getUserEmail(associatedDoc));
      applicationList.add(application);
    });
    applicationRepository.saveAll(applicationList);

    log.info(
        "Applied rules for customer " + customer.getId());
  }

  protected void setUserRanking(Application application, AppConfigs appConfigs) {
    var userNumber = Optional.ofNullable(application.getUserCount());
    userNumber.ifPresent(e-> {
      if (appConfigs.userRanking.floorEntry(application.getUserCount()) != null) {
        application.setUserRankingDerived(
            appConfigs.userRanking.floorEntry(application.getUserCount())
                .getValue());
      }
    });
  }

  protected void setVmRanking(Application application, AppConfigs appConfigs) {
    if (!application.getInfrastructures().isEmpty()) {
      if (appConfigs.vmCountRanking.floorEntry(application.getInfrastructures().size()) != null) {
        application.setVmRankingDerived(
            appConfigs.vmCountRanking.floorEntry(application.getInfrastructures().size())
                .getValue());
      }
    }
  }

//  private void setMigrationPatternScore(Application application, AppConfigs appConfigs) {
//    var primaryTech = Optional.ofNullable(application.getPrimaryTechnology());
//    var dbComponent = application.getComponents().stream()
//        .filter(e -> e.getComponent().getComponentType() != null &&
//                e.getComponent().getComponentType().equals("Database"))
//        .findFirst()
//        .map(e -> e.getComponent().getComponentType().toLowerCase())
//        .orElse("");
//    primaryTech.ifPresent(e -> {
//      var techVal = appConfigs.paasOptions.getOrDefault(e.toLowerCase(), (short) 0);
//      var dbVal = appConfigs.paasOptions.getOrDefault(dbComponent, (short) 0);
//      application.setMigrationPattern(String.valueOf(techVal + dbVal));
//    });
//
//    // TODO - Lookup code for Primary Tech & Component Type
//  }

  protected void setDerivedEffort(Application application, AppConfigs appConfigs) {
    if (!Strings.isNullOrEmpty(application.getUserRankingDerived()) &&
        !Strings.isNullOrEmpty(application.getVmRankingDerived()) &&
        !Strings.isNullOrEmpty(application.getBusinessCriticality()) &&
        !Strings.isNullOrEmpty(application.getDataClassification()) &&
        !Strings.isNullOrEmpty(application.getInterfaceRankingDerived()) &&
        !Strings.isNullOrEmpty(application.getMigrationPattern())) {
      var effort = appConfigs.userRankingWeight.getOrDefault(application.getUserRankingDerived(), (short) 0) +
          appConfigs.vmCountRankingWeight.getOrDefault(application.getVmRankingDerived(), (short) 0) +
          appConfigs.publicFacingWeight.getOrDefault(application.getPublicFacing(), (short) 0) +
          appConfigs.businessCriticalityWeight.getOrDefault(application.getBusinessCriticality(), (short) 0) +
          appConfigs.dataClassificationWeight.getOrDefault(application.getDataClassification(), (short) 0) +
          appConfigs.interfaceRankingWeight.getOrDefault(application.getInterfaceRankingDerived(), (short) 0) +
          appConfigs.migrationPatternWeight.getOrDefault(application.getMigrationPattern(), (short) 0);
      if (appConfigs.effortWeight.floorEntry(effort) != null) {
        application.setEffortDerived(appConfigs.effortWeight.floorEntry(effort).getValue());
      }
    }
  }

  protected void setBusinessBenefit(Application application, AppConfigs appConfigs) {
    var vmScore = appConfigs.vmCountRankingWeight.get(Strings.nullToEmpty(application.getVmRankingDerived()));
    var migrationScore = appConfigs.migrationPatternWeight.get(Strings.nullToEmpty(application.getMigrationPattern()));
    if (!Objects.isNull(vmScore) && !Objects.isNull(migrationScore)) {
      application.setBusinessBenefitDerived(appConfigs.businessValue.get((short) (vmScore + migrationScore)));
    }
  }

  public void setTechnologyHealthRag(Application application) {
    Optional.ofNullable(application.getTechnologies()).ifPresent(technologies -> technologies.forEach(technology -> {
      getTechnologyVersion(technology.getName(), technology.getVersion()).ifPresent(techVersion -> {
        technology.setHealthRagDerived(techVersion.getSupportStatusRAG().getLabel());
        technology.setEndOfLifeDate(techVersion.getEndOfSupportDate());
        technology.setSupportStatus(techVersion.getSupportStatus().getLabel());
      });
    }));
  }

  public void setHealthRag(Application application) {
    List<String> healthRags = new ArrayList<>();

    healthRags.addAll(
            emptyIfNull(application.getInfrastructures()).stream()
                    .map(appInfra -> appInfra.getInfrastructure().getHealthRAGDerived())
                    .collect(Collectors.toList()));

    healthRags.addAll(emptyIfNull(application.getComponents()).stream()
            .map(appComp -> appComp.getComponent().getHealthRAGDerived())
            .collect(Collectors.toList()));

    healthRags.addAll(emptyIfNull(application.getTechnologies()).stream()
            .map(Technology::getHealthRagDerived)
            .collect(Collectors.toList()));

    application.setHealthRAGDerived(rulesService.getEffectiveHealthRAG(healthRags));
  }

  protected void setMigrationPatternDerived (Application application) {
    List<String> derivedMigrationPatterns = new ArrayList<>();
    derivedMigrationPatterns.addAll(emptyIfNull(application.getInfrastructures()).stream()
            .map(appInfra -> appInfra.getInfrastructure().getMigrationPatternDerived())
            .collect(Collectors.toList()));
    derivedMigrationPatterns.addAll(emptyIfNull(application.getComponents()).stream()
            .map(appComp -> appComp.getComponent().getMigrationPatternDerived())
            .collect(Collectors.toList()));
    if(derivedMigrationPatterns.stream().anyMatch(s -> s == null || s.equalsIgnoreCase(MigrationPatternType.UNKNOWN.getType())))
      application.setMigrationPatternDerived(MigrationPatternType.UNKNOWN.getType());
    else if (derivedMigrationPatterns.stream().anyMatch(s -> s.equalsIgnoreCase(MigrationPatternType.REPLATFORM.getType())))
      application.setMigrationPatternDerived(MigrationPatternType.REPLATFORM.getType());
    else if (derivedMigrationPatterns.stream().anyMatch(s -> s.equalsIgnoreCase(MigrationPatternType.REHOST.getType())))
      application.setMigrationPatternDerived(MigrationPatternType.REHOST.getType());
    else
      application.setMigrationPatternDerived(MigrationPatternType.UNKNOWN.getType());
  }

  class AppConfigs {

    public AppConfigs(Customer customer) {
      this.userRanking = getFilteredRangeConfig(customer, "no_of_users_rating",
          CustomerConfig::getMin, CustomerConfig::getLabel);
      this.vmCountRanking = getFilteredRangeConfig(customer, "vm_count_rating",
          CustomerConfig::getMin, CustomerConfig::getLabel);
      this.effortWeight = getFilteredRangeConfig(customer, "effort",
          CustomerConfig::getMin, CustomerConfig::getLabel);
      this.businessCriticalityWeight = (Map<String, Short>) getFilteredConfig(customer,
          "business_criticality",
          CustomerConfig::getLabel, CustomerConfig::getRating);
      this.availabilitySla = (Map<String, String>) getFilteredConfig(customer,
          "availability_sla",
          CustomerConfig::getCode, CustomerConfig::getLabel);
      this.userRankingWeight = (Map<String, Short>) getFilteredConfig(customer,
          "no_of_users_rating",
          CustomerConfig::getLabel, CustomerConfig::getRating);
      this.vmCountRankingWeight = (Map<String, Short>) getFilteredConfig(customer,
          "vm_count_rating",
          CustomerConfig::getLabel, CustomerConfig::getRating);
      this.paasOptions = (Map<String, Short>) getFilteredConfig(customer,
          "paas_options_rating",
          e -> e.getLabel().toLowerCase(), CustomerConfig::getRating);
      this.publicFacingWeight = (Map<String, Short>) getFilteredConfig(customer,
          "public_facing",
          CustomerConfig::getLabel, CustomerConfig::getRating);
      this.interfaceRankingWeight = (Map<String, Short>) getFilteredConfig(customer,
          "interfaces_count_rating",
          CustomerConfig::getLabel, CustomerConfig::getRating);
      this.migrationPatternWeight = (Map<String, Short>) getFilteredConfig(customer,
          "migration_pattern_rating",
          CustomerConfig::getLabel, CustomerConfig::getRating);
      this.dataClassificationWeight = (Map<String, Short>) getFilteredConfig(customer,
          "data_classification_rating",
          CustomerConfig::getLabel, CustomerConfig::getRating);
      this.businessValue = (Map<Short, String>) getFilteredConfig(customer,
          "Business_value",
          CustomerConfig::getRating, CustomerConfig::getLabel);
      this.rtoValue = (Map<String, String>) getFilteredConfig(customer,
          "rto",
          CustomerConfig::getCode, CustomerConfig::getLabel);
      this.rpoValue = (Map<String, String>) getFilteredConfig(customer,
          "rpo",
          CustomerConfig::getCode, CustomerConfig::getLabel);
    }

    TreeMap<Integer, String> userRanking;
    Map<String, Short> userRankingWeight;
    TreeMap<Integer, String> vmCountRanking;
    Map<String, Short> vmCountRankingWeight;

    Map<String, String> businessCriticality;
    Map<String, String> availabilitySla;
    Map<String, Short> paasOptions;

    Map<String, Short> publicFacingWeight;
    Map<String, Short> businessCriticalityWeight;
    Map<String, Short> interfaceRankingWeight;
    Map<String, Short> migrationPatternWeight;
    Map<String, Short> dataClassificationWeight;
    TreeMap<Integer, String> effortWeight;
    Map<Short, String> businessValue;
    Map<String, String> rtoValue;
    Map<String, String> rpoValue;

    private TreeMap<Integer, String> getFilteredRangeConfig(Customer customer, String name,
                                                            Function<CustomerConfig, Integer> key,
                                                            Function<CustomerConfig, String> value) {
      return customer.getCustomerConfigs().stream()
          .filter(CustomerConfig -> CustomerConfig.getType().equals(name)).collect(
              Collectors.toMap(key, value, (oldValue, newValue) -> newValue, TreeMap::new));
    }

    private Map<?, ?> getFilteredConfig(Customer customer, String name,
                                        Function<CustomerConfig, ?> key, Function<CustomerConfig, ?> value) {
      return customer.getCustomerConfigs().stream()
          .filter(CustomerConfig -> CustomerConfig.getType().equals(name)
              && key.apply(CustomerConfig) != null && value.apply(CustomerConfig) != null)
          .collect(
              Collectors.toMap(key, value));
    }
  }

  public Optional<Product.Version> getTechnologyVersion(String name, String version) {
    Optional<Product.Version> techVersion = Optional.empty();
    if (StringUtils.hasText(name) && StringUtils.hasText(version)) {
      Optional<MatchedProduct> pt = productsService.fuzzySearch(ProductCategory.TECH, name, version);
      if (pt.isPresent() && pt.get().getVersion() != null)
        techVersion = Optional.of(pt.get().getVersion());
    }
    return techVersion;
  }

}
