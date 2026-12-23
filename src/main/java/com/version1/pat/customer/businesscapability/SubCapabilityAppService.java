package com.version1.pat.customer.businesscapability;

import com.version1.pat.boot.exception.ApiException;
import com.version1.pat.customer.portfolio.application.Application;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@Slf4j
public class SubCapabilityAppService {

    @Autowired
    private SubCapabilityAppRepository subCapabilityAppRepository;

    public void linkSubCapabilityToApp(Application application, SubCapability subCapability, String comments, Long customerId, Long capabilityId) {
        log.info("Inside linkSubCapabilityToApp method in SubCapabilityAppService for linking list of subCapabilities to applications that are associated to customer " + customerId + " for business "+ capabilityId);
        SubCapabilityApp subCapabilityApp = new SubCapabilityApp();
        List<SubCapabilityApp> subCapabilityApps = subCapabilityAppRepository.findByCustomerId(customerId);
        var optionalSubCapabilityApp = Optional.ofNullable(subCapabilityApps.stream().filter(capabilityApp -> application.getId().equals(capabilityApp.getApplication().getId()) && subCapability.getId().equals(capabilityApp.getSubCapability().getId())).findAny()).orElse(null);
        var descriptionUpdated =  ( optionalSubCapabilityApp.isPresent() ?  optionalSubCapabilityApp.get() : false ).equals(true) ? optionalSubCapabilityApp.get().getComments().equals(comments) : false;
        try {
            if (!(optionalSubCapabilityApp.isPresent())) {
                subCapabilityApp.setApplication(application);
                subCapabilityApp.setSubCapability(subCapability);
                subCapabilityApp.setComments(comments);
            } else if (optionalSubCapabilityApp.isPresent() && descriptionUpdated == false) {
                subCapabilityApp = optionalSubCapabilityApp.get();
                subCapabilityApp.setComments(comments);
            }
            subCapabilityAppRepository.save(subCapabilityApp);
        } catch (Exception e) {
            log.error("Exception found in linkSubCapabilityToApp method while linking application " + application.getId() + " to subCapability " + subCapability.getId() + " for customer " + customerId + " with message " + e.getMessage());
            throw new ApiException(e.getLocalizedMessage());
        }
    }
}
