package com.version1.pat.customer.portfolio.link_tables.infracomp;

import com.version1.pat.boot.exception.ApiException;
import com.version1.pat.customer.portfolio.component.Component;
import com.version1.pat.customer.portfolio.infrastructure.Infrastructure;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@Slf4j
public class InfraCompService {

    @Autowired
    private InfraCompRepository infraCompRepository;

    public void linkInfraToComp(Infrastructure infrastructure, Component component, String description, Long customerId) {
        log.info("Inside linkInfraToComp method in InfraCompService for linking list of infrastructures to component that are associated to customer " + customerId);
        InfraComp infrastructureComponent = new InfraComp();
        List<InfraComp> infraComps = infraCompRepository.findByCustomerId(customerId);
        var optionalInfraComp = Optional.ofNullable(infraComps.stream().filter(infraComp -> infrastructure.getId().equals(infraComp.getInfrastructure().getId()) && component.getId().equals(infraComp.getComponent().getId())).findAny()).orElse(null);
        var descriptionUpdated =  ( optionalInfraComp.isPresent() ?  optionalInfraComp.get() : false ).equals(true) ? optionalInfraComp.get().getDescription().equals(description) : false;
        try {
            if (!(optionalInfraComp.isPresent())) {
                infrastructureComponent.setInfrastructure(infrastructure);
                infrastructureComponent.setComponent(component);
                infrastructureComponent.setDescription(description);
            } else if (optionalInfraComp.isPresent() && descriptionUpdated == false) {
                infrastructureComponent = optionalInfraComp.get();
                infrastructureComponent.setDescription(description);
            }
            infraCompRepository.save(infrastructureComponent);
        } catch (Exception e) {
            log.error("Exception found in linkInfraToComp method while linking infrastructure " + infrastructure.getId() + " to component " + component.getId() + " for customer " + customerId + " with message " + e.getMessage());
            throw new ApiException(e.getLocalizedMessage());
        }
    }

    public List<InfraComp> findByCustomerId(Long customerId) {
        return infraCompRepository.findByCustomerId(customerId);
    }
}
