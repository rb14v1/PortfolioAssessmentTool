package com.version1.pat.customer.portfolio.component;

import com.version1.pat.customer.Customer;
import com.version1.pat.customer.portfolio.EntityService;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class ComponentService extends EntityService<Component, ComponentDto> {

    @Autowired
    private ComponentRepository componentRepository;

    public List<Component> getComponentsForCustomer(Long customerId) {
        log.info("Inside getComponentsForCustomer method for customer " + customerId);
        return componentRepository.getComponentsForCustomer(customerId);
    }

    public List<Component> getComponentsForInfrastructure(Long customerId, Long infrastructureId) {
        log.info("Inside getComponentsForInfrastructure method for getting list of component linked to customer " + customerId + " for infrastructure " + infrastructureId);
        return componentRepository.getComponentsForInfrastructure(customerId, infrastructureId);
    }

    public List<Component> getComponentsForApplication(Long customerId, Long applicationId) {
        log.info("Inside getComponentsForApplication method for getting list of component linked to customer " + customerId + " for application " + applicationId);
        return componentRepository.getComponentsForApplication(customerId, applicationId);
    }

    public List<Component> getUnlinkedComponentsForInfrastructure(Long customerId, Long infrastructureId) {
        log.info("Inside getUnlinkedComponentsForInfrastructure method for getting list of component unlinked to infrastructure " + infrastructureId + " for customer " + customerId);
        return componentRepository.getUnlinkedComponentsForInfrastructure(customerId, infrastructureId);
    }

    public List<Component> getUnlinkedComponentsForApplication(Long customerId, Long applicationId) {
        log.info("Inside getUnlinkedComponentsForApplication method for getting list of component unlinked to application " + applicationId + " for customer " + customerId);
        return componentRepository.getUnlinkedComponentsForApplication(customerId, applicationId);
    }

    public Component getComponentById(Long customerId, Long componentId) {
        log.info("Inside getComponentById method for getting component " + componentId + " record linked to customer " + customerId);
        return componentRepository.findById(componentId).get();
    }

    public List<Component> getUnlinkedComponentsForMigration(Long customerId) {
        log.info("Inside getUnlinkedComponentsForMigration method for getting list of components unlinked to migration");
        return componentRepository.getUnlinkedComponentsForMigration(customerId);
    }

    public void deleteComponent(Long customerId, Long componentId) {
        log.info("Inside deleteComponent method for deleting component " + componentId + " record linked to customer " + customerId);
        Optional<Component> component = componentRepository.findById(componentId);
        if (component.isPresent()) {
            componentRepository.deleteById(componentId);
        }
    }

    @Override
    protected ComponentRepository getRepo() {
        return this.componentRepository;
    }

    @Override
    protected Component newInstance() {
        return new Component();
    }

    @Override
    protected Set<Component> getEntities(Customer customer) {
        return customer.getComponents();
    }

}
