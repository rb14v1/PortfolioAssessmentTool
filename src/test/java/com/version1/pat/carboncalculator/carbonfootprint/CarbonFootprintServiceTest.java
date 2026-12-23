package com.version1.pat.carboncalculator.carbonfootprint;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.version1.pat.customer.Customer;
import com.version1.pat.customer.CustomerService;
import com.version1.pat.customer.portfolio.infrastructure.Infrastructure;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CarbonFootprintServiceTest {

    @Mock
    private CustomerService customerService;
    @Mock
    private CarbonFootprintRepository carbonFootprintRepository;
    @InjectMocks
    CarbonFootprintService carbonFootprintService;

    private CarbonFootprint carbonFootprint = new CarbonFootprint();
    private List<CarbonFootprint> mockCarbonFootprints = new ArrayList<>();

    @BeforeEach
    public void setUp() {
        Infrastructure infra = new Infrastructure();
        infra.setId(1L);
        infra.setName("Infra One");

        Customer mockCustomer = new Customer();
        mockCustomer.setId(1L);

        carbonFootprint.setId(1L);
        carbonFootprint.setClientId("TestID");
        carbonFootprint.setYear(1);
        carbonFootprint.setInfrastructure(infra);
        carbonFootprint.setCustomer(mockCustomer);

        mockCarbonFootprints.add(carbonFootprint);
    }

//    @Test
//    public void testGetCarbonFootprintForCustomer() {
//        Long customerId = 1L;
//        Long expected = 1L;
//
//        when(carbonFootprintRepository.findExistingClientId(customerId)).thenReturn("testId");
//        when(carbonFootprintRepository.getCarbonFootprintForCustomer(customerId)).thenReturn(mockCarbonFootprints);
//
//        List<CarbonFootprint> actual = carbonFootprintService.getCarbonFootprintForCustomer(1L);
//
//        verify(carbonFootprintRepository, times(1))
//                .getCarbonFootprintForCustomer(eq(customerId));
//
//        assertEquals(expected, actual.get(0).getId());
//    }

    @Test
    public void testFindByInfrastructureId() {
        Long customerId = 1L;

        when(carbonFootprintRepository.findByInfrastructureId(customerId, 1L)).thenReturn(mockCarbonFootprints);

        List<CarbonFootprint> actual = carbonFootprintService.findByInfrastructureId(customerId, "1");

        verify(carbonFootprintRepository, times(1))
            .findByInfrastructureId(eq(customerId), eq(1L));

        assertEquals(1L, actual.get(0).getId());
        assertEquals(1L, actual.get(0).getInfrastructure().getId());
    }

    @Test
    public void testFindByInfrastructureAndYear() {
        when(carbonFootprintRepository.findByInfrastructureIdAndYear(1L, 1, 1L))
            .thenReturn(carbonFootprint);

        CarbonFootprint result = carbonFootprintService.findByInfrastructureIdAndYear(1L, 1, "1");

        verify(carbonFootprintRepository, times(1))
            .findByInfrastructureIdAndYear(eq(1L), eq(1), eq(1L));
        assertEquals(1L, result.getId());
        assertEquals(1, result.getYear());
        assertEquals(1L, result.getInfrastructure().getId());
    }

    @Test
    void testGetCarbonFootprintSummaryForCustomer() {

        Customer mockCustomer = new Customer();
        mockCustomer.setId(1L);
        mockCustomer.setCarbonEmissions("{\"projections\":[{\"dataCenterEmissions\":{\"operationalEmissions\":0,\"embodiedEmissions\":0,\"totalEmissions\":100},\"cloudEmissions\":{\"greenerOperationalEmissions\":1221.4997485844765,\"operationalEmissions\":1221.4997485844765,\"embodiedEmissions\":42.01331881578948,\"totalEmissions\":12},\"dataCenterReductionFactor\":0,\"savings\":{\"totalSavings\":88,\"operationalEmissionSavings\":1221.4997485844765,\"embodiedEmissionSavings\":42.01331881578948},\"greenerOptionSavings\":1221.4997485844765,\"year\":1},{\"dataCenterEmissions\":{\"operationalEmissions\":0,\"embodiedEmissions\":0,\"totalEmissions\":100},\"cloudEmissions\":{\"greenerOperationalEmissions\":882.5335683522842,\"operationalEmissions\":882.5335683522842,\"embodiedEmissions\":30.3546228444079,\"totalEmissions\":91.8881911966921},\"dataCenterReductionFactor\":0,\"savings\":{\"totalSavings\":8.8881911966921,\"operationalEmissionSavings\":882.5335683522842,\"embodiedEmissionSavings\":30.3546228444079},\"greenerOptionSavings\":882.5335683522842,\"year\":2},{\"dataCenterEmissions\":{\"operationalEmissions\":0,\"embodiedEmissions\":0,\"totalEmissions\":100},\"cloudEmissions\":{\"greenerOperationalEmissions\":674.8734197189916,\"operationalEmissions\":674.8734197189916,\"embodiedEmissions\":23.212180089118718,\"totalEmissions\":69.0855998081104},\"dataCenterReductionFactor\":0,\"savings\":{\"totalSavings\":31.0855998081104,\"operationalEmissionSavings\":674.8734197189916,\"embodiedEmissionSavings\":23.212180089118718},\"greenerOptionSavings\":674.8734197189916,\"year\":3},{\"dataCenterEmissions\":{\"operationalEmissions\":0,\"embodiedEmissions\":0,\"totalEmissions\":100},\"cloudEmissions\":{\"greenerOperationalEmissions\":548.3346535216807,\"operationalEmissions\":548.3346535216807,\"embodiedEmissions\":18.859896322408957,\"totalEmissions\":56.1945498440897},\"dataCenterReductionFactor\":0,\"savings\":{\"totalSavings\":44.1945498440897,\"operationalEmissionSavings\":548.3346535216807,\"embodiedEmissionSavings\":18.859896322408957},\"greenerOptionSavings\":548.3346535216807,\"year\":4},{\"dataCenterEmissions\":{\"operationalEmissions\":0,\"embodiedEmissions\":0,\"totalEmissions\":100},\"cloudEmissions\":{\"greenerOperationalEmissions\":475.13197727653636,\"operationalEmissions\":475.13197727653636,\"embodiedEmissions\":16.342100163367363,\"totalEmissions\":49.47407743990374},\"dataCenterReductionFactor\":0,\"savings\":{\"totalSavings\":51.47407743990374,\"operationalEmissionSavings\":475.13197727653636,\"embodiedEmissionSavings\":16.342100163367363},\"greenerOptionSavings\":475.13197727653636,\"year\":5}]}");

        when(customerService.getCustomerById(1L)).thenReturn(mockCustomer);

        Map<String, String> emissionSummary = carbonFootprintService.getCarbonFootprintSummaryForCustomer(1L);

        // Assertions
        assertNotNull(emissionSummary);
        assertNotNull(emissionSummary.get("totalSavings"));
        assertNotNull(emissionSummary.get("totalSavingsPercentage"));
        assertNull(emissionSummary.get("calculatedOn"));
        assertEquals("223.64241828879594", emissionSummary.get("totalSavings"));
        assertEquals("44.728483657759185", emissionSummary.get("totalSavingsPercentage"));
    }

    @Test
    void testGetCarbonFootprintSummaryWithNonZeroReductionFactor() {

        Customer mockCustomer = new Customer();
        mockCustomer.setId(1L);
        mockCustomer.setCarbonEmissions("{\"projections\":[{\"dataCenterEmissions\":{\"operationalEmissions\":0,\"embodiedEmissions\":0,\"totalEmissions\":100},\"cloudEmissions\":{\"greenerOperationalEmissions\":1221.4997485844765,\"operationalEmissions\":1221.4997485844765,\"embodiedEmissions\":42.01331881578948,\"totalEmissions\":12},\"dataCenterReductionFactor\":20,\"savings\":{\"totalSavings\":88,\"operationalEmissionSavings\":1221.4997485844765,\"embodiedEmissionSavings\":42.01331881578948},\"greenerOptionSavings\":1221.4997485844765,\"year\":1},{\"dataCenterEmissions\":{\"operationalEmissions\":0,\"embodiedEmissions\":0,\"totalEmissions\":100},\"cloudEmissions\":{\"greenerOperationalEmissions\":882.5335683522842,\"operationalEmissions\":882.5335683522842,\"embodiedEmissions\":30.3546228444079,\"totalEmissions\":91.8881911966921},\"dataCenterReductionFactor\":20,\"savings\":{\"totalSavings\":8.8881911966921,\"operationalEmissionSavings\":882.5335683522842,\"embodiedEmissionSavings\":30.3546228444079},\"greenerOptionSavings\":882.5335683522842,\"year\":2},{\"dataCenterEmissions\":{\"operationalEmissions\":0,\"embodiedEmissions\":0,\"totalEmissions\":100},\"cloudEmissions\":{\"greenerOperationalEmissions\":674.8734197189916,\"operationalEmissions\":674.8734197189916,\"embodiedEmissions\":23.212180089118718,\"totalEmissions\":69.0855998081104},\"dataCenterReductionFactor\":20,\"savings\":{\"totalSavings\":31.0855998081104,\"operationalEmissionSavings\":674.8734197189916,\"embodiedEmissionSavings\":23.212180089118718},\"greenerOptionSavings\":674.8734197189916,\"year\":3},{\"dataCenterEmissions\":{\"operationalEmissions\":0,\"embodiedEmissions\":0,\"totalEmissions\":100},\"cloudEmissions\":{\"greenerOperationalEmissions\":548.3346535216807,\"operationalEmissions\":548.3346535216807,\"embodiedEmissions\":18.859896322408957,\"totalEmissions\":56.1945498440897},\"dataCenterReductionFactor\":20,\"savings\":{\"totalSavings\":44.1945498440897,\"operationalEmissionSavings\":548.3346535216807,\"embodiedEmissionSavings\":18.859896322408957},\"greenerOptionSavings\":548.3346535216807,\"year\":4},{\"dataCenterEmissions\":{\"operationalEmissions\":0,\"embodiedEmissions\":0,\"totalEmissions\":100},\"cloudEmissions\":{\"greenerOperationalEmissions\":475.13197727653636,\"operationalEmissions\":475.13197727653636,\"embodiedEmissions\":16.342100163367363,\"totalEmissions\":49.47407743990374},\"dataCenterReductionFactor\":20,\"savings\":{\"totalSavings\":51.47407743990374,\"operationalEmissionSavings\":475.13197727653636,\"embodiedEmissionSavings\":16.342100163367363},\"greenerOptionSavings\":475.13197727653636,\"year\":5}],\"calculatedOn\":\"2024-03-07T10:00:59.4433153+00:00\"}");

        when(customerService.getCustomerById(1L)).thenReturn(mockCustomer);

        Map<String, String> emissionSummary = carbonFootprintService.getCarbonFootprintSummaryForCustomer(1L);

        // Assertions
        assertNotNull(emissionSummary);
        assertNotNull(emissionSummary.get("totalSavings"));
        assertNotNull(emissionSummary.get("totalSavingsPercentage"));
        assertNotNull(emissionSummary.get("calculatedOn"));
        assertEquals("0.0", emissionSummary.get("totalSavings"));
        assertEquals("0.0", emissionSummary.get("totalSavingsPercentage"));
        assertEquals("2024-03-07T10:00:59.4433153+00:00", emissionSummary.get("calculatedOn"));
    }

}