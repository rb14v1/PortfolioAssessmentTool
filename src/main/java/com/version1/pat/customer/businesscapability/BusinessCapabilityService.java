package com.version1.pat.customer.businesscapability;

import com.version1.pat.boot.exception.ApiException;
import com.version1.pat.customer.Customer;
import com.version1.pat.customer.CustomerService;
import com.version1.pat.customer.documents.DocumentService;
import com.version1.pat.customer.documents.DocumentType;
import com.version1.pat.customer.migration.wave.migrationrecord.MigrationRecordService;
import com.version1.pat.customer.migration.wave.migrationrecord.MigrationStatus;
import com.version1.pat.customer.portfolio.EntityType;
import com.version1.pat.customer.portfolio.application.Application;
import com.version1.pat.customer.portfolio.rules.RulesService;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Slf4j
public class BusinessCapabilityService {

    @Autowired
    private BusinessCapabilityRepository businessCapabilityRepository;

    @Autowired
    private SubCapabilityRepository subCapabilitiesRepository;

    @Autowired
    private CustomerService customerService;

    @Autowired
    private SubCapabilityAppService subCapabilityAppService;

    @Autowired
    private DocumentService documentService;

    @Autowired
    private RulesService rulesService;

    @Autowired
    private MigrationRecordService migrationRecordService;

    @Autowired
    protected ModelMapper modelMapper;

    public List<BusinessCapability> getbusinesscapabilitiesforcustomer(Long customerId) {
        log.info("Entered into getbusinesscapabilitiesforcustomer() method for fetching list of business capabilities details for customer " + customerId);
        return businessCapabilityRepository.getbusinesscapabilitiesforcustomer(customerId);
    }

    public BusinessCapability getBusinessCapabilityById(Long customerId, Long capabilityId) {
        log.info("Entered into getBusinessCapabilityById() method for fetching business capabilities details for business capability " + capabilityId + " associated with customer " + customerId);
        return businessCapabilityRepository.findById(capabilityId).get();
    }

    public List<SubCapability> getSubCapabilitiesForBusiness(Long capabilityId) {
        log.info("Entered into getSubCapabilitiesForBusiness() method for fetching list of sub capabilities details for business capability " + capabilityId);
        return subCapabilitiesRepository.getSubCapabilitiesForBusiness(capabilityId);
    }

    public List<SubCapability> getSubCapabilitiesForApplication(Long capabilityId, Long applicationId) {
        log.info("Entered into getSubCapabilitiesForApplication() method for fetching list of sub capabilities details associated with application " + applicationId + " for business capability " + capabilityId);
        return subCapabilitiesRepository.getSubCapabilitiesForApplication(capabilityId, applicationId);
    }

    public void saveBusinessCapabilities(Long customerId, List<CapabilityDto> businessCapabilities) {
        log.info("Entered into saveBusinessCapabilities service class method to save business capabilities details with customer " + customerId);
        Customer customer = customerService.getCustomerByIdWithEagerLoad(customerId);
        try {
            businessCapabilities.forEach(businessCapability -> {
                log.info("Saving business capabilities " + businessCapability.getName() + " with customer " + customerId);
                BusinessCapability capability = modelMapper.map(businessCapability, BusinessCapability.class);
                capability.setCustomer(customer);
                businessCapabilityRepository.save(capability);
            });
        } catch (Exception e) {
            log.info("Exception occurred in saveBusinessCapabilities service class method while saving business capabilities details with customer " + customerId);
            throw new ApiException(e.getMessage());
        }
    }

    public void saveSubCapabilities(Long customerId, Long capabilityId, List<CapabilityDto> subCapabilities) {
        log.info("Entered into saveSubCapabilities service class method to save sub capabilities details with customer " + customerId + " for business capability " + capabilityId);
        Customer customer = customerService.getCustomerByIdWithEagerLoad(customerId);
        var businessCapability = Optional.ofNullable(customer.getBusinessCapabilities().stream().filter(capability -> capability.getId().equals(capabilityId)).findAny()).orElse(null);
        try {
            if ( businessCapability.isPresent()) {
                subCapabilities.forEach(capabilityDto -> {
                    log.info("Saving sub capabilities " + capabilityDto.getName() + " with customer " + customerId + " for business " + capabilityId);
                    SubCapability subCapability = modelMapper.map(capabilityDto, SubCapability.class);
                    subCapability.setBusinessCapability(businessCapability.get());
                    subCapabilitiesRepository.save(subCapability);
                });
            }
        } catch (Exception e) {
            log.info("Exception occurred in saveSubCapabilities service class method while saving sub capabilities details with customer " + customerId + " for business capability " + capabilityId);
            throw new ApiException(e.getMessage());
        }
    }

    public SubCapability getSubCapabilityById(Long capabilityId, Long subCapabilityId) {
        log.info("Entered into getSubCapabilityById() method for fetching sub capability " + subCapabilityId + " details for business capability " + capabilityId);
        return subCapabilitiesRepository.getSubCapabilityById(capabilityId, subCapabilityId);
    }

    public List<SubCapability> getUnlinkedSubCapabilitiesForApplication(Long capabilityId, Long applicationId) {
        log.info("Entered into getUnlinkedSubCapabilitiesForApplication() method for fetching list of sub capabilities details unlinked with application " + applicationId + " for business capability " + capabilityId);
        return subCapabilitiesRepository.getUnlinkedSubCapabilitiesForApplication(capabilityId, applicationId);
    }

    public void linkSubCapabilitiesToApplications(Long customerId, Long capabilityId, List<SubCapabilitiesToAppLinkingDto> subCapabilitiesToAppLinkingDtoList) {
        log.info("Inside linkSubCapabilitiesToApplications method for linking list of subCapabilities to applications that are associated to customer " + customerId + " for business "+ capabilityId);
        Customer customer = customerService.getCustomerByIdWithEagerLoad(customerId);
        var businessCapability = customer.getBusinessCapabilities().stream().filter(capability -> capability.getId().equals(capabilityId)).findAny();
        if (businessCapability.isPresent())
        {
            subCapabilitiesToAppLinkingDtoList.forEach(subCapabilitiesToAppLinkingDto -> {
                var application = customer.getApplications().stream().filter(app -> app.getId().equals(subCapabilitiesToAppLinkingDto.getApplicationId())).findAny();
                var subCapability = businessCapability.get().getSubCapabilities().stream().filter(subcapability -> subcapability.getId().equals(subCapabilitiesToAppLinkingDto.getSubCapabilityId())).findAny();
                if (application.isPresent() && subCapability.isPresent()) {
                    subCapabilityAppService.linkSubCapabilityToApp(application.get(), subCapability.get(),subCapabilitiesToAppLinkingDto.getComments(), customerId, capabilityId);
                }
            });
            subCapabilitiesToAppLinkingDtoList.forEach(subCapabilitiesToAppLinkingDto -> {
                Optional<SubCapability> subCapability = businessCapability.get().getSubCapabilities().stream().filter(subcapability -> subcapability.getId().equals(subCapabilitiesToAppLinkingDto.getSubCapabilityId())).findAny();
                subCapability.ifPresent(subCap -> {
                    if (Optional.ofNullable(subCap.getApplications()).filter(capabilityApps -> !capabilityApps.isEmpty()).isPresent()) {
                        subCap.setHealthRAG(RulesService.getEffectiveHealthRAG(subCap.getApplications().stream().map(SubCapabilityApp::getApplication).map(Application::getHealthRAGDerived).collect(Collectors.toList())));
                        List<MigrationStatus> migrationStatuses = migrationRecordService.getAssociatedMigrationStatusList(subCap.getApplications().stream().map(SubCapabilityApp::getApplication).map(Application::getId).collect(Collectors.toList()), EntityType.APPLICATION.toString());
                        subCap.setMigrationStatus(migrationRecordService.getEffectiveMigrationStatus(migrationStatuses));
                        subCapabilitiesRepository.save(subCap);
                    }
                });
            });
        }
    }

    public void uploadBusinessCapabilityDocument(MultipartFile file, Long customerId, Long capabilityId) throws IOException {
        log.info("entered into uploadBusinessCapabilityDocument method for customer " + customerId + " for business capability " + capabilityId);
        documentService.uploadDocument(file, customerId, DocumentType.BUSINESS_CAPABILITY.getType(), Long.toString(capabilityId));
    }

    public void deleteBusinessCapabilities(Long customerId, List<Long> idList) {
        log.info("Inside deleteBusinessCapabilities() service class method to delete respective list of business capabilities " + idList + " associated to customer " + customerId);
        List<BusinessCapability> businessCapabilities = businessCapabilityRepository.getBusinessCapabilitiesForDeletion(customerId, idList);
        businessCapabilityRepository.deleteAll(businessCapabilities);
    }

    public void deleteSubCapabilities(Long customerId, Long capabilityId, List<Long> idList) {
        log.info("Inside deleteSubCapabilities() service class method to delete respective list of sub capabilities " + idList + " linked to business capability " + capabilityId + " associated to customer " + customerId);
        List<SubCapability> subCapabilities = subCapabilitiesRepository.getSubCapabilitiesForCapability(capabilityId, idList);
        subCapabilitiesRepository.deleteAll(subCapabilities);
    }

    public CapabilitiesSummaryDto getCapabilitiesSummaryForCustomer(Long customerId) {
        log.info("Inside getCapabilitiesSummaryForCustomer service method for fetching capability summary associated with customer " + customerId);
        List<BusinessCapability> capabilities = businessCapabilityRepository.getbusinesscapabilitiesforcustomer(customerId);
        CapabilitiesSummaryDto dto = new CapabilitiesSummaryDto();
        dto.setTotalBusinessCapabilities(String.valueOf(capabilities.size()));
        dto.setTotalSubCapabilities(String.valueOf(capabilities.stream().map(BusinessCapability::getSubCapabilities).flatMap(Collection::stream).collect(Collectors.toList()).size()));
        return dto;
    }

    public void updateSubCapabilitiesHealthRagForApplication(Application application) {
        log.info("Inside updateSubCapabilitiesHealthRagForApplication service method for saving list capabilities with updated health rag values for application " + application.getName());
        List<SubCapability> capabilities = application.getSubCapabilities().stream().map(SubCapabilityApp::getSubCapability).collect(Collectors.toList());
        Optional.ofNullable(capabilities).filter(subCaps -> !subCaps.isEmpty()).ifPresent(capability -> {
            capability.forEach(subCapability -> {
                subCapability.setHealthRAG(RulesService.getEffectiveHealthRAG(subCapability.getApplications().stream().map(SubCapabilityApp::getApplication).map(Application::getHealthRAGDerived).collect(Collectors.toList())));
            });
        });
        subCapabilitiesRepository.saveAll(capabilities);
    }
}
