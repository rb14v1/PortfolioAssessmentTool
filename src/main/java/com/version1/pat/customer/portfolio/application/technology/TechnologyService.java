package com.version1.pat.customer.portfolio.application.technology;

import com.version1.pat.customer.Customer;
import com.version1.pat.customer.CustomerService;
import com.version1.pat.customer.businesscapability.BusinessCapabilityService;
import com.version1.pat.customer.portfolio.application.Application;
import com.version1.pat.customer.portfolio.application.ApplicationService;
import com.version1.pat.customer.portfolio.rules.ApplicationRules;
import com.version1.pat.validation.annotations.ProductField;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.validation.ConstraintViolation;
import javax.validation.Validator;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
public class TechnologyService {

    @Autowired
    private CustomerService customerService;

    @Autowired
    private TechnologyRepository technologyRepository;

    @Autowired
    private ApplicationService applicationService;

    @Autowired
    private BusinessCapabilityService capabilityService;

    @Autowired
    private ApplicationRules applicationRules;

    @Autowired
    private Validator validator;

    @Autowired
    protected ModelMapper modelMapper;

    public List<Technology> getTechnologiesForApplication(Long customerId, Long applicationId) {
        log.info("Entered into getTechnologies service class method to fetch technologies details for the customer " + customerId + " associated with application " + applicationId);
        return technologyRepository.getTechnologiesForApplication(applicationId);
    }

    public void saveTechnologies(Long customerId, List<TechnologyDto> dtos) {
        log.info("Entered into saveTechnologies service class method to save technologies details for the customer " + customerId);
        Customer customer = customerService.getCustomerById(customerId);
        List<Technology> technologies = new ArrayList<>();
        List<TechnologyDto> validDtos = getValidDtos(customerId, dtos);
        Optional.ofNullable(validDtos).ifPresent(dtoList -> dtoList.forEach(technologyDto -> {
            Application linkedApplication = customer.getApplications()
                    .stream()
                    .filter(application -> technologyDto.getApplicationId() != null && application.getId().equals(technologyDto.getApplicationId()))
                    .findAny()
                    .orElse(null);
            technologyDto.setApplication(linkedApplication);
            Technology technology = modelMapper.map(technologyDto, Technology.class);
            technologies.add(technology);
        }));
        Optional.ofNullable(technologies)
                .filter(tech -> !tech.isEmpty())
                .ifPresent(technologyRepository::saveAll);
        Optional.ofNullable(technologies)
                .filter(list -> !list.isEmpty())
                .ifPresent(techList -> setLinkedAppAndSubCapabilitiesHealthRag(customerId, techList));
    }

    List<TechnologyDto> getValidDtos(Long customerId, List<TechnologyDto> dtos) {
        log.info("Entered into getValidDtos service class method to validate incoming technologies details for the customer " + customerId);
        List<TechnologyDto> erredTechs = new ArrayList<>();
        List<TechnologyDto> validDtos = new ArrayList<>();
        dtos.forEach(technologyDto -> {
            Set<ConstraintViolation<TechnologyDto>> violations = validator.validate(technologyDto);
            for (var violation : violations) {
                ProductField productField = technologyDto.getClass().getDeclaredAnnotation(ProductField.class);
                if (violation.getMessage().equals(productField.message())) {
                    erredTechs.add(technologyDto);
                }
            }
        });

        if (!erredTechs.isEmpty()) {
            validDtos = dtos.stream().filter(dto -> erredTechs.stream().noneMatch(technologyDto -> dto.getName().equals(technologyDto.getName()))).collect(Collectors.toList());
            if (validDtos.size() == 0) {
                log.info("No records out of " + dtos.size() +" persisted due to invalid technology details passed");
                return null;
            }
            log.info("Total " + validDtos.size() + " records out of " + dtos.size() + " persisted");
            return validDtos;
        }
        return dtos;
    }

    public void setLinkedAppAndSubCapabilitiesHealthRag(Long customerId, List<Technology> technologies){
        log.info("Entered into setLinkedAppAndSubCapabilitiesHealthRag service class method to update linked application and sub capabilities health rag for customer " + customerId);
        List<Application> applications = applicationService.getLinkedApplicationsForCustomer(customerId);
        List<Application> matchedApps = applications.stream()
                .filter(application -> technologies.stream()
                        .anyMatch(technology -> technology.getApplicationId().equals(application.getId())))
                .collect(Collectors.toList());
        Optional.ofNullable(matchedApps).ifPresent(appList -> appList.forEach(app -> {
            applicationRules.setTechnologyHealthRag(app);
            technologyRepository.saveAll(app.getTechnologies());
            applicationService.updateApplicationHealthRag(app);
            capabilityService.updateSubCapabilitiesHealthRagForApplication(app);
        }));
    }

}
