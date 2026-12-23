package com.version1.pat.customer.portfolio.link_tables.appcomp;

import com.version1.pat.boot.exception.ApiException;
import com.version1.pat.customer.portfolio.application.Application;
import com.version1.pat.customer.portfolio.component.Component;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@Slf4j
public class AppCompService {

    @Autowired
    private AppCompRepository appCompRepository;

    public void linkAppToComp(Application application, Component component, String description, Long customerId) {
        log.info("Inside linkAppToComp method in AppCompService for linking list of components to applications that are associated to customer " + customerId);
        AppComp applicationComponent = new AppComp();
        List<AppComp> appCompos = appCompRepository.findByCustomerId(customerId);
        var optionalAppComp = Optional.ofNullable(appCompos.stream().filter(appCompo -> application.getId().equals(appCompo.getApplication().getId()) && component.getId().equals(appCompo.getComponent().getId())).findAny()).orElse(null);
        var descriptionUpdated =  ( optionalAppComp.isPresent() ?  optionalAppComp.get() : false ).equals(true) ? optionalAppComp.get().getDescription().equals(description) : false;
        try {
            if (!(optionalAppComp.isPresent())) {
                applicationComponent.setApplication(application);
                applicationComponent.setComponent(component);
                applicationComponent.setDescription(description);
            } else if (optionalAppComp.isPresent() && descriptionUpdated == false) {
                applicationComponent = optionalAppComp.get();
                applicationComponent.setDescription(description);
            }
            appCompRepository.save(applicationComponent);
        } catch (Exception e) {
            log.error("Exception found in linkAppToComp method while linking application " + application.getId() + " to component " + component.getId() + " for customer " + customerId + " with message " + e.getMessage());
            throw new ApiException(e.getLocalizedMessage());
        }
    }

    public List<AppComp> findByCustomerId(Long customerId) {
        return appCompRepository.findByCustomerId(customerId);
    }
}
