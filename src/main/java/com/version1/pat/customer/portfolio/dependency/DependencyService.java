package com.version1.pat.customer.portfolio.dependency;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import com.version1.pat.customer.Customer;
import com.version1.pat.customer.CustomerService;
import com.version1.pat.customer.portfolio.EntityService;
import com.version1.pat.customer.portfolio.application.ApplicationsToDependenciesLinkingDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class DependencyService extends EntityService<Dependency, DependencyDto> {

    @Autowired
    private DependencyRepository dependencyRepository;

    @Autowired
    private CustomerService customerService;

    public List<Dependency> getDependenciesForCustomer(Long customerId) {
        log.info("Inside getDependenciesForCustomer method for customer " + customerId);
        return dependencyRepository.getDependenciesForCustomer(customerId);
    }

    public List<Dependency> getDependenciesForApplication(Long customerId, Long applicationId) {
        log.info("Inside getDependenciesForApplication method for getting list of dependency linked to customer " + customerId + " for application " + applicationId);
        return dependencyRepository.getDependenciesForApplication(customerId, applicationId);
    }

    public List<Dependency> getUnlinkedDependenciesForApplication(Long customerId, Long applicationId) {
        log.info("Inside getUnlinkedDependenciesForApplication method for getting list of dependency unlinked to application " + applicationId + " for customer " + customerId);
        return dependencyRepository.getUnlinkedDependenciesForApplication(customerId, applicationId);
    }

    public Dependency getDependencyById(Long customerId, Long dependencyId) {
        log.info("Inside getDependencyById method for getting dependency " + dependencyId + " record linked to customer " + customerId);
        return dependencyRepository.findById(dependencyId).get();
    }

    public void linkDependenciesToApplications(Long customerId, List<ApplicationsToDependenciesLinkingDto> applicationsToDependenciesLinkingDto) {
        log.info("Inside linkDependenciesToApplications method for linking list of dependencies to applications that are associated to customer " + customerId);
        Customer customer = customerService.getCustomerById(customerId);
        applicationsToDependenciesLinkingDto.forEach(applicationsToDependenciesDto -> {
            var application = customer.getApplications().stream().filter(app -> app.getId().equals(applicationsToDependenciesDto.getApplicationId())).findAny();
            var dependency = customer.getDependencies().stream().filter(dep -> dep.getId().equals(applicationsToDependenciesDto.getDependencyId())).findAny();
            if (application.isPresent() && dependency.isPresent()) {
                dependency.get().setApplication(application.get());
                dependencyRepository.save(dependency.get());
            }
        });
    }

    public void deleteDependency(Long customerId, Long dependencyId) {
        log.info("Inside deleteDependency method for deleting dependency " + dependencyId + " record linked to customer " + customerId);
        Optional<Dependency> dependency = dependencyRepository.findById(dependencyId);
        if (dependency.isPresent()) {
            dependencyRepository.deleteById(dependencyId);
        }
    }

    @Override
    protected Dependency newInstance() {
        return new Dependency();
    }

    @Override
    protected Set<Dependency> getEntities(Customer customer) {
        return customer.getDependencies();
    }

    @Override
    protected DependencyRepository getRepo() {
        return this.dependencyRepository;
    }

}
