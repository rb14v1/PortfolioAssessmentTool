package com.version1.pat.customer.portfolio.datacentre;

import com.version1.pat.customer.Customer;
import com.version1.pat.customer.CustomerService;
import com.version1.pat.customer.portfolio.infrastructure.Infrastructure;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Slf4j
public class DataCentreService {

    @Autowired
    private DataCentreRepository dataCentreRepository;

    @Autowired
    private CustomerService customerService;

    @Autowired
    protected ModelMapper modelMapper;
    public List<DataCentre> getDataCentres(Long customerId) {
        log.info("Entered into getDataCentres service class method to fetch data centers associated with customer " + customerId);
        return dataCentreRepository.getDataCentres(customerId);
    }

    public DataCentre getDataCentreById(Long dataCentreId, Long customerId) {
        log.info("Entered into getDataCentreById service class method to fetch data center " + dataCentreId + " details associated with customer " + customerId);
        return dataCentreRepository.findById(dataCentreId).get();
    }

    public void saveDataCentres(Long customerId, List<DataCentreDto> dataCentreDtos) {
        log.info("Entered into saveDataCentres service class method to save data centers details with customer " + customerId);
        Customer customer = customerService.getCustomerById(customerId);
        dataCentreDtos.forEach(dataCentreDto -> {
            log.info("Saving data centre " + dataCentreDto.getName() + " with customer " + customerId);
            DataCentre dataCentre = modelMapper.map(dataCentreDto, DataCentre.class);
            dataCentre.setCustomer(customer);
            dataCentreRepository.save(dataCentre);
        });
    }

    public void deleteDataCenter(Long dataCentreId, Long customerId) {
        log.info("Entered into deleteDataCenter service class method to delete data center " + dataCentreId + " details associated with customer " + customerId);
        Optional<DataCentre> dataCentre = dataCentreRepository.findById(dataCentreId);
        if (dataCentre.isPresent()){
            dataCentre.get().getCustomer().getInfrastructures().stream()
                    .filter(infrastructure -> infrastructure.getDataCentre() != null && infrastructure.getDataCentre().getId().equals(dataCentreId))
                    .forEach(infrastructure -> {
                        infrastructure.setDataCentre(null);
                    });
            dataCentre.get().setCustomer(null);
            dataCentreRepository.deleteById(dataCentreId);
        }
    }
}
