package com.version1.pat.customer.portfolio.datacentre;

import com.version1.pat.customer.Customer;
import com.version1.pat.customer.CustomerRepository;
import com.version1.pat.customer.portfolio.infrastructure.Infrastructure;
import com.version1.pat.customer.portfolio.infrastructure.InfrastructureRepository;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.Commit;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

import javax.transaction.Transactional;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("application-test")
@TestPropertySource(locations = "classpath:application-test.properties")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@Transactional
public class DataCentreServiceIntegrationTest {

    @Autowired
    private DataCentreService dataCentreService;

    @Autowired
    private DataCentreRepository dataCentreRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private InfrastructureRepository infrastructureRepository;

    private Customer customer = new Customer();

    private DataCentreDto dataCentreDto = new DataCentreDto();

    private DataCentre dataCentre = new DataCentre();

    @BeforeAll
    @Commit
    public void beforeSetup() {

        customer.setCustomerName("Project 1");
        customer = customerRepository.save(customer);

    }

    @Test
    @Order(1)
    @Commit
    public void saveDataCentreTest(){
        dataCentreDto.setName("Data centre 1");
        dataCentreDto.setLocation("Test");
        dataCentreService.saveDataCentres(customer.getId(), Arrays.asList(dataCentreDto));
        List<DataCentre> dataCentres = dataCentreRepository.getDataCentres(customer.getId());
        Optional<DataCentre> savedDataCentre = dataCentres.stream()
                .filter(dc -> dc.getName().equalsIgnoreCase(dataCentreDto.getName()))
                .findFirst();
        assertTrue(savedDataCentre.isPresent());
        assertTrue(dataCentreDto.getName().equalsIgnoreCase(savedDataCentre.get().getName()));

    }

    @Test
    @Order(2)
    public void getDataCentreTest(){
        List<DataCentre> dataCentreList = dataCentreService.getDataCentres(customer.getId());
        assertEquals(dataCentreList.isEmpty(), false);
    }

    @Test
    @Order(3)
    public void getDataCentreByIdTest(){
        List<DataCentre> dataCentreList = dataCentreService.getDataCentres(customer.getId());
        DataCentre dataCentreById = dataCentreService.getDataCentreById(dataCentreList.get(0).getId(), customer.getId());
        assertEquals(dataCentreById.getId(), dataCentreList.get(0).getId());
        assertEquals(dataCentreById.getName(), dataCentreList.get(0).getName());
    }

    @Test
    @Order(4)
    public void deleteDataCentreTest(){
        List<DataCentre> dataCentreList = dataCentreService.getDataCentres(customer.getId());
        Infrastructure infrastructure = new Infrastructure();
        infrastructure.setDataCentre(dataCentreService.getDataCentreById(dataCentreList.get(0).getId(), customer.getId()));
        infrastructure.setCustomer(customer);
        infrastructure.setName("Associated Infra");
        customer.setInfrastructures(new HashSet<>(Arrays.asList(infrastructure)));
        infrastructure = infrastructureRepository.save(infrastructure);
        customer = customerRepository.save(customer);
        dataCentreService.deleteDataCenter(dataCentreList.get(0).getId(), customer.getId());

        Customer latestCustomer = customerRepository.findById(customer.getId()).get();
        assertNull(latestCustomer.getDataCenters());
        assertEquals(latestCustomer.getInfrastructures().size(), 1);
        assertEquals(latestCustomer.getInfrastructures().stream().anyMatch(infrastructure1 -> infrastructure1.getDataCentre() == null), true);

        Optional<Infrastructure> infrastructure1 = infrastructureRepository.findById(infrastructure.getId());
        assertNotNull(infrastructure1);
        assertNull(infrastructure1.get().getDataCentre());

        Optional<DataCentre> optionalDataCentre = dataCentreRepository.findById(dataCentreList.get(0).getId());
        assertEquals(optionalDataCentre.isEmpty(), true);
    }

}
