package com.version1.pat.customer.portfolio.infrastructure;

import com.version1.pat.boot.exception.ApiException;
import com.version1.pat.customer.Customer;
import com.version1.pat.customer.portfolio.EntityService;
import com.version1.pat.customer.portfolio.datacentre.DataCentre;
import com.version1.pat.customer.portfolio.datacentre.DataCentreService;
import com.version1.pat.customer.portfolio.link_tables.infracomp.InfraCompService;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class InfrastructureService extends EntityService<Infrastructure, InfrastructureDto> {

    @Autowired
    private InfrastructureRepository infrastructureRepository;

    @Autowired
    private InfraCompService infraCompService;

    @Autowired
    private DataCentreService dataCentreService;

    public List<Infrastructure> getInfrastructuresForCustomer(Long customerId) {
        log.info("Inside getInfrastructuresForCustomer method for customer " + customerId);
        return infrastructureRepository.getInfrastructuresForCustomer(customerId);
    }

    public List<Infrastructure> getInfrastructuresForApplication(Long customerId, Long applicationId) {
        log.info("Inside getInfrastructuresForApplication method for getting list of infrastructure linked for customer " + customerId + " for application " + applicationId);
        return infrastructureRepository.getInfrastructuresForApplication(customerId, applicationId);
    }

    public List<Infrastructure> getInfrastructuresForComponent(Long customerId, Long componentId) {
        log.info("Inside getInfrastructuresForComponent method for getting list of infrastructure linked for customer " + customerId + " for component " + componentId);
        return infrastructureRepository.getInfrastructuresForComponent(customerId, componentId);
    }

    public List<Infrastructure> getUnlinkedInfrastructuresForApplication(Long customerId, Long applicationId) {
        log.info("Inside getUnlinkedInfrastructuresForApplication method for getting list of infrastructure unlinked to application " + applicationId + " for customer " + customerId);
        return infrastructureRepository.getUnlinkedInfrastructuresForApplication(customerId, applicationId);
    }

    public List<Infrastructure> getUnlinkedInfrastructuresForComponent(Long customerId, Long componentId) {
        log.info("Inside getUnlinkedInfrastructuresForComponent method for getting list of infrastructure unlinked to component " + componentId + " for customer " + customerId);
        return infrastructureRepository.getUnlinkedInfrastructuresForComponent(customerId, componentId);
    }

    public Infrastructure getInfrastructureById(Long customerId, Long infrastructureId) {
        log.info("Inside getInfrastructureById method for getting infrastructure " + infrastructureId + " record linked to customer " + customerId);
        return infrastructureRepository.findById(infrastructureId).get();
    }

    public List<Infrastructure> getUnlinkedInfrastructuresForMigration(Long customerId) {
        log.info("Inside getUnlinkedInfrastructuresForMigration method for getting list of infrastructure unlinked to migration");
        return infrastructureRepository.getUnlinkedInfrastructuresForMigration(customerId);
    }

    public void linkInfrastructuresToComponents(Long customerId, List<InfrastructuresToComponentsLinkingDto> infrastructuresToComponentsLinkingList) {
        log.info("Inside linkInfrastructuresToComponents method for linking list of components to infrastructures that are associated to customer " + customerId);
        Customer customer = customerService.getCustomerByIdWithEagerLoad(customerId);
        infrastructuresToComponentsLinkingList.forEach(infrastructuresToComponentsLinkingDto -> {
            var component = customer.getComponents().stream().filter(comp -> comp.getId().equals(infrastructuresToComponentsLinkingDto.getComponentId())).findAny();
            var infrastructure = customer.getInfrastructures().stream().filter(infra -> infra.getId().equals(infrastructuresToComponentsLinkingDto.getInfrastructureId())).findAny();
            if (component.isPresent() && infrastructure.isPresent()) {
                infraCompService.linkInfraToComp(infrastructure.get(), component.get(), infrastructuresToComponentsLinkingDto.getDescription(), customerId);
            }
        });
    }

    public void deleteInfrastructure(Long customerId, Long infrastructureId) {
        log.info("Inside deleteInfrastructure method for deleting infrastructure " + infrastructureId + " record linked to customer " + customerId);
        Optional<Infrastructure> infrastructure = infrastructureRepository.findById(infrastructureId);
        if (infrastructure.isPresent()) {
            infrastructureRepository.deleteById(infrastructureId);
        }
    }

    @Override
    public void saveList(List<InfrastructureDto> dtoList) {
        List<Infrastructure> infrastructureList = getInfrastructuresForCustomer(dtoList.get(0).getCustomerId());
        List<DataCentre> dataCentres = dataCentreService.getDataCentres(dtoList.get(0).getCustomerId());
        dtoList.stream().forEach(infrastructureDto -> {
            if (infrastructureDto.getHostId() != null) {
                var machine = Optional.ofNullable(infrastructureList.stream().filter(infra -> infra.getId().equals(infrastructureDto.getHostId())).findAny());
                machine.ifPresent(m -> {
                    if (m.get().getMachineType().equalsIgnoreCase("physical")) {
                        infrastructureDto.setHost(m.get());
                    } else {
                        log.error("Given infrastructure " + infrastructureDto.getName() + " is not a physical machine");
                        throw new ApiException("Given infrastructure " + infrastructureDto.getName() + " is not a physical machine");
                    }
                });
            }
            if (dataCentres.size() != 0 && infrastructureDto.getDataCentreId() != null && infrastructureDto.getMachineType().equalsIgnoreCase("physical")) {
                var dataCenter = Optional.ofNullable(dataCentres.stream().filter(centre -> centre.getId().equals(infrastructureDto.getDataCentreId())).findAny());
                dataCenter.ifPresent(centre -> {
                    infrastructureDto.setDataCentre(centre.get());
                });
            } else if (infrastructureDto.getDataCentreId() == null) {
                var infrastructure = infrastructureList.stream().filter(infra -> infrastructureDto.getId() != null && infra.getId().equals(infrastructureDto.getId()) && infra.getDataCentre() != null).findAny();
                infrastructure.ifPresent(infra -> {
                    infra.setDataCentre(null);
                });
            }
        });
        super.saveList(dtoList);
    }

    @Override
    protected InfrastructureRepository getRepo() {
        return this.infrastructureRepository;
    }

    @Override
    protected Infrastructure newInstance() {
        return new Infrastructure();
    }

    @Override
    protected Set<Infrastructure> getEntities(Customer customer) {
        return customer.getInfrastructures();
    }

}
