package com.version1.pat.customer;

import com.version1.pat.customer.businesscapability.CapabilityDto;
import com.version1.pat.customer.migration.wave.migrationrecord.MigrationRecord;
import com.version1.pat.customer.portfolio.Dto;
import com.version1.pat.customer.portfolio.DtoList;
import com.version1.pat.customer.portfolio.EntityType;
import com.version1.pat.customer.portfolio.application.ApplicationDto;
import com.version1.pat.customer.portfolio.component.ComponentDto;
import com.version1.pat.customer.portfolio.dependency.DependencyDto;
import com.version1.pat.customer.portfolio.infrastructure.InfrastructureDto;
import com.version1.pat.customer.user.CustomerUser;
import com.version1.pat.util.AuthUtils;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

import static org.apache.commons.collections4.SetUtils.emptyIfNull;

@Service
@Slf4j
public class CustomerDtoMapper {

    private ModelMapper modelMapper;

    @Autowired
    public CustomerDtoMapper(ModelMapper modelMapper) {
        this.modelMapper = modelMapper;
    }

    public CustomerDto toDto(Customer customer) {
        log.info("Entered mapper.toDto");

        CustomerDto customerDto = modelMapper.map(customer, CustomerDto.class);
        customerDto.setApplications(new DtoList<>());
        customerDto.setComponents(new DtoList<>());
        customerDto.setInfrastructures(new DtoList<>());
        customerDto.setDependencies(new DtoList<>());
        customerDto.setBusinessCapabilities(new HashSet<>());

        log.info("Mapping " + customer.getApplications().size() + " applications");
        customer.getApplications().stream().forEach(app -> {
            ApplicationDto dto = modelMapper.map(app, ApplicationDto.class);
            dto.setLinkedInfrastructureIds(app.getInfrastructures().stream().map(appInfra -> {
                return appInfra.getInfrastructure().getId();
            }).collect(Collectors.toSet()));
            dto.setLinkedComponentIds(app.getComponents().stream().map(appComp -> {
                return appComp.getComponent().getId();
            }).collect(Collectors.toSet()));
            dto.setLinkedSubCapabilityIds(emptyIfNull(app.getSubCapabilities()).stream().map(capabilityApp -> {
                return capabilityApp.getSubCapability().getId();
            }).collect(Collectors.toSet()));
            if ( customer.getProjects() != null ) {
                Optional<MigrationRecord> migrationRecord = getMigrationRecord(customer, dto, EntityType.APPLICATION);
                migrationRecord.ifPresent(record -> dto.setWaveName(record.getMigrationWave().getName()));
                migrationRecord.ifPresent(record -> dto.setMigrationStatus(record.getStatus()));
            }
            customerDto.getApplications().add(dto);
        });

        log.info("Mapping " + customer.getComponents().size() + " components");
        customer.getComponents().stream().forEach(component -> {
            ComponentDto dto = modelMapper.map(component, ComponentDto.class);
            dto.setLinkedInfrastructureIds(component.getInfrastructures().stream().map(appInfra -> {
                return appInfra.getInfrastructure().getId();
            }).collect(Collectors.toSet()));
            dto.setLinkedApplicationIds(component.getApplications().stream().map(appComp -> {
                return appComp.getApplication().getId();
            }).collect(Collectors.toSet()));
            if ( customer.getProjects() != null ) {
                Optional<MigrationRecord> migrationRecord = getMigrationRecord(customer, dto, EntityType.COMPONENT);
                migrationRecord.ifPresent(record -> dto.setWaveName(record.getMigrationWave().getName()));
                migrationRecord.ifPresent(record -> dto.setMigrationStatus(record.getStatus()));
            }
            customerDto.getComponents().add(dto);
        });

        log.info("Mapping " + customer.getInfrastructures().size() + " infrastructures");
        customer.getInfrastructures().stream().forEach(infrastructure -> {
            InfrastructureDto dto = modelMapper.map(infrastructure, InfrastructureDto.class);
            dto.setLinkedApplicationIds(infrastructure.getApplications().stream().map(appInfra -> {
                return appInfra.getApplication().getId();
            }).collect(Collectors.toSet()));
            dto.setLinkedComponentIds(infrastructure.getComponents().stream().map(appComp -> {
                return appComp.getComponent().getId();
            }).collect(Collectors.toSet()));
            if ( customer.getProjects() != null ) {
                Optional<MigrationRecord> migrationRecord = getMigrationRecord(customer, dto, EntityType.INFRASTRUCTURE);
                migrationRecord.ifPresent(record -> dto.setWaveName(record.getMigrationWave().getName()));
                migrationRecord.ifPresent(record -> dto.setMigrationStatus(record.getStatus()));
            }
            customerDto.getInfrastructures().add(dto);
        });

        log.info("Mapping " + customer.getDependencies().size() + " dependencies");
        customer.getDependencies().stream().forEach(dependency -> {
            DependencyDto dto = modelMapper.map(dependency, DependencyDto.class);
            customerDto.getDependencies().add(dto);
        });

        log.info("Mapping " + customer.getBusinessCapabilities().size() + " business capabilities");
        customer.getBusinessCapabilities().stream().forEach(capability -> {
            CapabilityDto dto = modelMapper.map(capability, CapabilityDto.class);
            dto.setLinkedSubCapabilities(new HashSet<>(emptyIfNull(capability.getSubCapabilities())));
            customerDto.getBusinessCapabilities().add(dto);
        });

        log.info("Mapping " + customer.getCustomerUsers().size() + " customer users");
        Optional<Boolean> isCustomerAdmin = customer.getCustomerUsers().stream().filter(customerUser -> customerUser.getUserEmail().equals(AuthUtils.getLoggedInUserEmail())).findAny().map(CustomerUser::getIsCustomerAdmin);
        isCustomerAdmin.ifPresent(customerDto::setIsUserCustomerAdmin);

        log.info("Finished mapping dto");
        return customerDto;
    }

    Optional<MigrationRecord> getMigrationRecord(Customer customer, Dto dto, EntityType entityType) {
        return customer.getProjects().stream()
                .flatMap(project -> project.getMigration().getWaves().stream())
                .flatMap(migrationWave -> migrationWave.getMigrationRecords().stream())
                .filter(migrationRecord -> migrationRecord.getPortfolioEntityId().equals(dto.getId()) && migrationRecord.getPortfolioEntityType().equals(entityType))
                .findAny();
    }
}
