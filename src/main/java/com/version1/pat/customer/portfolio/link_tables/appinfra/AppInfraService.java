package com.version1.pat.customer.portfolio.link_tables.appinfra;

import com.version1.pat.boot.exception.ApiException;
import com.version1.pat.customer.portfolio.application.Application;
import com.version1.pat.customer.portfolio.infrastructure.Infrastructure;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@Slf4j
public class AppInfraService {

    @Autowired
    private AppInfraRepository appInfraRepository;

    public void linkAppToInfra(Application application, Infrastructure infrastructure, String description, Long customerId) {
        log.info("Inside linkAppToInfra method in AppInfraService for linking list of infrastructures to applications that are associated to customer " + customerId);
        AppInfra applicationInfrastructure = new AppInfra();
        List<AppInfra> appInfras = appInfraRepository.findByCustomerId(customerId);
        var optionalAppInfra = Optional.ofNullable(appInfras.stream().filter(appInfra -> application.getId().equals(appInfra.getApplication().getId()) && infrastructure.getId().equals(appInfra.getInfrastructure().getId())).findAny()).orElse(null);
        var descriptionUpdated =  ( optionalAppInfra.isPresent() ?  optionalAppInfra.get() : false ).equals(true) ? optionalAppInfra.get().getDescription().equals(description) : false;
        try {
            if (!(optionalAppInfra.isPresent())) {
                applicationInfrastructure.setApplication(application);
                applicationInfrastructure.setInfrastructure(infrastructure);
                applicationInfrastructure.setDescription(description);
            } else if (optionalAppInfra.isPresent() && descriptionUpdated == false) {
                applicationInfrastructure = optionalAppInfra.get();
                applicationInfrastructure.setDescription(description);
            }
            appInfraRepository.save(applicationInfrastructure);
        } catch (Exception e) {
            log.error("Exception found in linkAppToInfra method while linking application " + application.getId() + " to infrastructure " + infrastructure.getId() + " for customer " + customerId + " with message " + e.getMessage());
            throw new ApiException(e.getLocalizedMessage());
        }
    }

    public List<AppInfra> findByCustomerId(Long customerId) {
        return appInfraRepository.findByCustomerId(customerId);
    }
}
