package com.version1.pat.customer.portfolio.application;

import com.version1.pat.customer.Customer;
import com.version1.pat.customer.portfolio.EntityService;
import com.version1.pat.customer.portfolio.dependency.DependencyService;
import com.version1.pat.customer.portfolio.link_tables.appcomp.AppCompService;
import com.version1.pat.customer.portfolio.link_tables.appinfra.AppInfraService;

import java.util.*;
import java.util.stream.Collectors;

import com.version1.pat.customer.portfolio.rules.ApplicationRules;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import static org.apache.commons.collections4.SetUtils.emptyIfNull;

@Service
@Slf4j
public class ApplicationService extends EntityService<Application, ApplicationDto> {

    @Autowired
    private ApplicationRepository applicationRepository;

    @Autowired
    private DependencyService dependencyService;

    @Autowired
    private AppInfraService appInfraService;

    @Autowired
    private AppCompService appCompService;

    @Autowired
    private ApplicationRules applicationRules;

    @Autowired
    private ModelMapper modelMapper;

    public List<ApplicationDto> getApplicationsForCustomer(Long customerId) {
        log.info("Inside getApplicationsForCustomer method for getting list of application linked for customer " + customerId);
        List<ApplicationDto> applicationDtos = new ArrayList<>();
        List<Application> applicationList =  applicationRepository.getApplicationsForCustomer(customerId);
        applicationList.stream().forEach(application -> {
            ApplicationDto dto = modelMapper.map(application, ApplicationDto.class);
            dto.setLinkedSubCapNames(emptyIfNull(application.getSubCapabilities()).stream().map(capabilityApp -> {
                return capabilityApp.getSubCapability().getName();
            }).collect(Collectors.toSet()));
            dto.setLinkedBusinessCapNames(emptyIfNull(application.getSubCapabilities()).stream().map(capabilityApp -> {
                return capabilityApp.getSubCapability().getBusinessCapability().getName();
            }).collect(Collectors.toSet()));
            applicationDtos.add(dto);
        });
        return applicationDtos;
    }

    public List<Application> getApplicationsForInfrastructure(Long customerId, Long infrastructureId) {
        log.info("Inside getApplicationsForInfrastructure method for getting list of application linked for customer " + customerId + " for infrastructure " + infrastructureId);
        return applicationRepository.getApplicationsForInfrastructure(customerId, infrastructureId);
    }

    public List<Application> getApplicationsForComponent(Long customerId, Long componentId) {
        log.info("Inside getApplicationsForComponent method for getting list of application linked for customer " + customerId + " for component " + componentId);
        return applicationRepository.getApplicationsForComponent(customerId, componentId);
    }

    public List<Application> getUnlinkedApplicationsForInfrastructure(Long customerId, Long infrastructureId) {
        log.info("Inside getUnlinkedApplicationsForInfrastructure method for getting list of application unlinked for infrastructure " + infrastructureId);
        return applicationRepository.getUnlinkedApplicationsForInfrastructure(customerId, infrastructureId);
    }

    public List<Application> getUnlinkedApplicationsForComponent(Long customerId, Long componentId) {
        log.info("Inside getUnlinkedApplicationsForComponent method for getting list of application unlinked for component " + componentId);
        return applicationRepository.getUnlinkedApplicationsForComponent(customerId, componentId);
    }

    public List<Application> getUnlinkedApplicationsForDependency(Long customerId, Long dependencyId) {
        log.info("Inside getUnlinkedApplicationsForDependency method for getting list of application unlinked for dependency " + dependencyId);
        return applicationRepository.getUnlinkedApplicationsForDependency(customerId, dependencyId);
    }

    public List<Application> getUnlinkedApplicationsForMigration(Long customerId) {
        log.info("Inside getUnlinkedApplicationsForMigration method for getting list of applications unlinked to migration");
        return applicationRepository.getUnlinkedApplicationsForMigration(customerId);
    }

    public void deleteApplication(Long customerId, Long applicationId) {
        log.info("Inside deleteApplication method for deleting application " + applicationId + " record linked to customer " + customerId);
        Optional<Application> application = applicationRepository.findById(applicationId);
        if (application.isPresent()) {
            applicationRepository.deleteById(applicationId);
        }
    }

    public Application getApplicationById(Long customerId, Long applicationId) {
        log.info("Inside getApplicationById method for getting application " + applicationId + " record linked to customer " + customerId);
        return applicationRepository.findById(applicationId).get();
    }

    public void linkApplicationsToInfrastructures(Long customerId, List<ApplicationToInfrastructureLinkingDto> applicationToInfrastructureLinkingList) {
        log.info("Inside linkApplicationsToInfrastructures method for linking list of infrastructures to applications that are associated to customer " + customerId);
        Customer customer = customerService.getCustomerByIdWithEagerLoad(customerId);
        applicationToInfrastructureLinkingList.forEach(applicationToInfrastructureDto -> {
            var application = customer.getApplications().stream().filter(app -> app.getId().equals(applicationToInfrastructureDto.getApplicationId())).findAny();
            var infrastructure = customer.getInfrastructures().stream().filter(infra -> infra.getId().equals(applicationToInfrastructureDto.getInfrastructureId())).findAny();
            if (application.isPresent() && infrastructure.isPresent()) {
                appInfraService.linkAppToInfra(application.get(), infrastructure.get(), applicationToInfrastructureDto.getDescription(), customerId);
            }
        });
    }

    public void linkApplicationsToComponents(Long customerId, List<ApplicationsToComponentsLinkingDto> applicationsToComponentsLinkingList) {
        log.info("Inside linkApplicationsToComponents method for linking list of components to applications that are associated to customer " + customerId);
        Customer customer = customerService.getCustomerByIdWithEagerLoad(customerId);
        applicationsToComponentsLinkingList.forEach(applicationsToComponentsLinkingDto -> {
            var application = customer.getApplications().stream().filter(app -> app.getId().equals(applicationsToComponentsLinkingDto.getApplicationId())).findAny();
            var component = customer.getComponents().stream().filter(comp -> comp.getId().equals(applicationsToComponentsLinkingDto.getComponentId())).findAny();
            if (application.isPresent() && component.isPresent()) {
                appCompService.linkAppToComp(application.get(), component.get(),applicationsToComponentsLinkingDto.getDescription(), customerId);
            }
        });
    }

    void linkApplicationsToDependencies(Long customerId, List<ApplicationsToDependenciesLinkingDto> applicationsToDependenciesLinkingDto) {
        log.info("Inside linkApplicationsToDependencies method for linking list of applications to dependencies that are associated to customer " + customerId);
        dependencyService.linkDependenciesToApplications(customerId, applicationsToDependenciesLinkingDto);
    }

    public List<Application> getApplicationsForSubCapability(Long customerId, Long subCapabilityId) {
        log.info("Inside getApplicationsForSubCapability method for fetching list of applications linked to sub capability " + subCapabilityId + "  that are associated to customer " + customerId);
        return applicationRepository.getApplicationsForSubCapability(customerId, subCapabilityId);
    }

    public List<Application> getUnlinkedApplicationsForSubCapability(Long customerId, Long subCapabilityId) {
        log.info("Inside getUnlinkedApplicationsForSubCapability method for fetching list of applications unlinked to sub capability " + subCapabilityId + "  that are associated to customer " + customerId);
        return applicationRepository.getUnlinkedApplicationsForSubCapability(customerId, subCapabilityId);
    }

    public List<Application> getLinkedApplicationsForCustomer(Long customerId){
        log.info("Inside getApplicationsForCustomer for fetching linked application object details from customer " + customerId);
        return applicationRepository.getApplicationsForCustomer(customerId);
    }

    public void updateApplicationHealthRag(Application application) {
        log.info("Inside updateApplicationHealthRag method for updating health rag details for application " + application.getName());
        applicationRules.setHealthRag(application);
        applicationRepository.save(application);
    }

    @Override
    protected ApplicationRepository getRepo() {
        return this.applicationRepository;
    }

    @Override
    protected Application newInstance() {
        return new Application();
    }

    @Override
    protected Set<Application> getEntities(Customer customer) {
        return customer.getApplications();
    }

}

