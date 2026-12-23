package com.version1.pat.carboncalculator.carbonfootprint;

import com.version1.pat.carboncalculator.integration.CarbonCalculatorHttpClient;
import com.version1.pat.carboncalculator.integration.CarbonCalculatorService;
import com.version1.pat.carboncalculator.integration.model.request.Workload;
import com.version1.pat.customer.Customer;
import com.version1.pat.customer.documents.Document;
import com.version1.pat.customer.documents.DocumentService;
import com.version1.pat.customer.portfolio.datacentre.DataCentre;
import com.version1.pat.customer.portfolio.infrastructure.Infrastructure;
import com.version1.pat.customer.portfolio.infrastructure.InfrastructureRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import static com.version1.pat.customer.documents.DocumentType.AZURE_MIGRATE;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
public class CarbonCalculatorServiceTest {

    @Mock
    private InfrastructureRepository infrastructureRepository;
    @Mock
    private DocumentService documentService;
    @Mock
    private CarbonCalculatorHttpClient httpClient;

    @InjectMocks
    CarbonCalculatorService carbonCalculatorService;

    Customer mockCustomer = new Customer();

    Document document = new Document();
    Infrastructure hostMachine = new Infrastructure();

    Infrastructure virtualMachine = new Infrastructure();

    Infrastructure hostMachine1 = new Infrastructure();

    Infrastructure virtualMachine1 = new Infrastructure();

    DataCentre centre = new DataCentre();

    DataCentre centre1 = new DataCentre();

    List<Infrastructure> serverList = new ArrayList<>();

    @BeforeEach
    public void setUp() {
        Infrastructure infra = new Infrastructure();
        infra.setId(1L);
        infra.setName("Infra One");

        mockCustomer.setId(1L);

        document.setId(1L);
        document.setDocumentType(AZURE_MIGRATE.getType());
        document.setCustomer(mockCustomer);

        centre.setId(1L);
        centre.setName("Pluto");
        centre.setCarbonIntensity((short) 296);
        centre.setPue(BigDecimal.valueOf(1.82));
        centre.setCustomer(mockCustomer);

        centre1.setId(2L);
        centre1.setName("Neptune");
        centre1.setCarbonIntensity((short) 296);
        centre1.setPue(BigDecimal.valueOf(1.41));
        centre1.setCustomer(mockCustomer);

        hostMachine.setId(1L);
        hostMachine.setName("HOST1");
        hostMachine.setCustomer(mockCustomer);
        hostMachine.setMachineType("Physical");
        hostMachine.setInScope(true);
        hostMachine.setDataCentre(centre);
        hostMachine.setCores((short) 28);
        hostMachine.setProcessor("Intel Xeon 3070");
        hostMachine.setThreads((short) 56);
        hostMachine.setSockets(5);
        hostMachine.setRam(383);
        hostMachine.setTier1StorageCount((short) 1);
        hostMachine.setTier2StorageCount((short) 2);
        hostMachine.setTier3StorageCount((short) 3);
        hostMachine.setTier4StorageCount((short) 4);

        hostMachine1.setId(2L);
        hostMachine1.setName("HOST2");
        hostMachine1.setCustomer(mockCustomer);
        hostMachine1.setMachineType("Physical");
        hostMachine1.setInScope(true);
        hostMachine1.setDataCentre(centre1);
        hostMachine1.setCores((short) 48);
        hostMachine1.setProcessor("Core i3");
        hostMachine1.setThreads((short) 128);
        hostMachine1.setSockets(2);
        hostMachine1.setRam(48);
        hostMachine1.setTier1StorageCount((short) 11);
        hostMachine1.setTier2StorageCount((short) 22);
        hostMachine1.setTier3StorageCount((short) 33);
        hostMachine1.setTier4StorageCount((short) 44);

        virtualMachine.setId(3L);
        virtualMachine.setName("VIR01");
        virtualMachine.setCustomer(mockCustomer);
        virtualMachine.setVmHost("Standard_v2");
        virtualMachine.setMachineType("Virtual");
        virtualMachine.setHost(hostMachine);
        virtualMachine.setInScope(true);
        virtualMachine.setCores((short) 4);
        virtualMachine.setActualProcessorUtilization(String.valueOf(25.43));
        virtualMachine.setRam(1048);
        virtualMachine.setHddCount((short) 1);
        virtualMachine.setSsdCount((short) 1);
        virtualMachine.setRecommendedProvider("Azure");
        virtualMachine.setRecommendedRegion("North Europe");
        virtualMachine.setRecommendedSize(String.valueOf(24));
        virtualMachine.setRecommendedUpTime(24);
        virtualMachine.setTier1StorageCount((short) 1);
        virtualMachine.setTier2StorageCount((short) 2);
        virtualMachine.setTier3StorageCount((short) 3);
        virtualMachine.setTier4StorageCount((short) 4);

        virtualMachine1.setId(4L);
        virtualMachine1.setName("VIR02");
        virtualMachine1.setCustomer(mockCustomer);
        virtualMachine1.setVmHost("Standard_v1");
        virtualMachine1.setMachineType("Virtual");
        virtualMachine1.setHost(hostMachine1);
        virtualMachine1.setInScope(true);
        virtualMachine1.setCores((short) 8);
        virtualMachine1.setActualProcessorUtilization(String.valueOf(35.43));
        virtualMachine1.setRam(2048);
        virtualMachine1.setHddCount((short) 1);
        virtualMachine1.setSsdCount((short) 1);
        virtualMachine1.setRecommendedProvider("Aws");
        virtualMachine1.setRecommendedRegion("West Europe");
        virtualMachine1.setRecommendedSize(String.valueOf(24));
        virtualMachine1.setRecommendedUpTime(20);
        virtualMachine1.setTier1StorageCount((short) 1);
        virtualMachine1.setTier2StorageCount((short) 2);
        virtualMachine1.setTier3StorageCount((short) 3);
        virtualMachine1.setTier4StorageCount((short) 4);


    }

    @Test
    public void testGetWorkloadsForSingleHost() {
        serverList.addAll(Arrays.asList(hostMachine,virtualMachine));
        List<Workload> workloads = new ArrayList<>();
        serverList.stream().forEach(infrastructure -> {
            workloads.add(carbonCalculatorService.fetchWorkloadDetails(infrastructure, 1L));
        });

        List<Workload> properWorkloads = workloads.stream().filter(Objects::nonNull).collect(Collectors.toList());
        assertFalse(properWorkloads.isEmpty());
        assertTrue(properWorkloads.stream().anyMatch(workload2 -> workload2.getDataCenterVirtualMachine() != null && workload2.getDataCenterVirtualMachine().getDataCentre().equalsIgnoreCase(centre.getName())));
        assertTrue(properWorkloads.stream().anyMatch(workload2 -> workload2.getDataCenterVirtualMachine() != null && workload2.getDataCenterVirtualMachine().getName().equalsIgnoreCase(virtualMachine.getName())));
        assertTrue(properWorkloads.stream().anyMatch(workload2 -> workload2.getDataCenterVirtualMachine() != null && workload2.getDataCenterVirtualMachine().getHostMachine().getProcessor().equalsIgnoreCase(hostMachine.getProcessor())));
        assertTrue(properWorkloads.stream().anyMatch(workload2 -> workload2.getDataCenterVirtualMachine() != null && workload2.getDataCenterVirtualMachine().getDataCentre().equalsIgnoreCase(centre.getName())));
        assertTrue(properWorkloads.stream().anyMatch(workload2 -> workload2.getCloudVirtualMachine() != null && workload2.getCloudVirtualMachine().getUniqueId().equalsIgnoreCase(virtualMachine.getId() +"_"+ virtualMachine.getName())));
        assertTrue(properWorkloads.stream().anyMatch(workload2 -> workload2.getCloudVirtualMachine() != null && workload2.getCloudVirtualMachine().getRegion().equalsIgnoreCase(virtualMachine.getRecommendedRegion())));
        assertTrue(properWorkloads.stream().anyMatch(workload2 -> workload2.getCloudVirtualMachine() != null && workload2.getCloudVirtualMachine().getProvider().equalsIgnoreCase(virtualMachine.getRecommendedProvider())));
        assertTrue(properWorkloads.stream().anyMatch(workload2 -> workload2.getCloudVirtualMachine() != null && workload2.getCloudVirtualMachine().getName().equalsIgnoreCase(virtualMachine.getRecommendedSize())));
    }

    @Test
    public void testGetWorkloadsForMultipleHosts() {
        serverList.addAll(Arrays.asList(hostMachine,hostMachine1,virtualMachine,virtualMachine1));
        List<Workload> workloads = new ArrayList<>();
        serverList.stream().forEach(infrastructure -> {
            workloads.add(carbonCalculatorService.fetchWorkloadDetails(infrastructure, 1L));
        });

        List<Workload> properWorkloads = workloads.stream().filter(Objects::nonNull).collect(Collectors.toList());

        assertFalse(properWorkloads.isEmpty());
        assertTrue(properWorkloads.stream().anyMatch(workload2 -> workload2.getDataCenterVirtualMachine() != null && workload2.getDataCenterVirtualMachine().getDataCentre().equalsIgnoreCase(centre.getName())));
        assertTrue(properWorkloads.stream().anyMatch(workload2 -> workload2.getDataCenterVirtualMachine() != null && workload2.getDataCenterVirtualMachine().getName().equalsIgnoreCase(virtualMachine.getName())));
        assertTrue(properWorkloads.stream().anyMatch(workload2 -> workload2.getDataCenterVirtualMachine() != null && workload2.getDataCenterVirtualMachine().getHostMachine().getProcessor().equalsIgnoreCase(hostMachine.getProcessor())));
        assertTrue(properWorkloads.stream().anyMatch(workload2 -> workload2.getDataCenterVirtualMachine() != null && workload2.getDataCenterVirtualMachine().getDataCentre().equalsIgnoreCase(centre.getName())));
        assertTrue(properWorkloads.stream().anyMatch(workload2 -> workload2.getCloudVirtualMachine() != null && workload2.getCloudVirtualMachine().getUniqueId().equalsIgnoreCase(virtualMachine.getId() +"_"+ virtualMachine.getName())));
        assertTrue(properWorkloads.stream().anyMatch(workload2 -> workload2.getCloudVirtualMachine() != null && workload2.getCloudVirtualMachine().getRegion().equalsIgnoreCase(virtualMachine.getRecommendedRegion())));
        assertTrue(properWorkloads.stream().anyMatch(workload2 -> workload2.getCloudVirtualMachine() != null && workload2.getCloudVirtualMachine().getProvider().equalsIgnoreCase(virtualMachine.getRecommendedProvider())));
        assertTrue(properWorkloads.stream().anyMatch(workload2 -> workload2.getCloudVirtualMachine() != null && workload2.getCloudVirtualMachine().getName().equalsIgnoreCase(virtualMachine.getRecommendedSize())));

        //hostMachine1 & virtualMachine1 details
        assertTrue(properWorkloads.stream().anyMatch(workload2 -> workload2.getDataCenterVirtualMachine() != null && workload2.getDataCenterVirtualMachine().getDataCentre().equalsIgnoreCase(centre1.getName())));
        assertTrue(properWorkloads.stream().anyMatch(workload2 -> workload2.getDataCenterVirtualMachine() != null && workload2.getDataCenterVirtualMachine().getName().equalsIgnoreCase(virtualMachine1.getName())));
        assertTrue(properWorkloads.stream().anyMatch(workload2 -> workload2.getDataCenterVirtualMachine() != null && workload2.getDataCenterVirtualMachine().getHostMachine().getProcessor().equalsIgnoreCase(hostMachine1.getProcessor())));
        assertTrue(properWorkloads.stream().anyMatch(workload2 -> workload2.getDataCenterVirtualMachine() != null && workload2.getDataCenterVirtualMachine().getDataCentre().equalsIgnoreCase(centre1.getName())));
        assertTrue(properWorkloads.stream().anyMatch(workload2 -> workload2.getCloudVirtualMachine() != null && workload2.getCloudVirtualMachine().getUniqueId().equalsIgnoreCase(virtualMachine1.getId() +"_"+ virtualMachine1.getName())));
        assertTrue(properWorkloads.stream().anyMatch(workload2 -> workload2.getCloudVirtualMachine() != null && workload2.getCloudVirtualMachine().getRegion().equalsIgnoreCase(virtualMachine1.getRecommendedRegion())));
        assertTrue(properWorkloads.stream().anyMatch(workload2 -> workload2.getCloudVirtualMachine() != null && workload2.getCloudVirtualMachine().getProvider().equalsIgnoreCase(virtualMachine1.getRecommendedProvider())));
        assertTrue(properWorkloads.stream().anyMatch(workload2 -> workload2.getCloudVirtualMachine() != null && workload2.getCloudVirtualMachine().getName().equalsIgnoreCase(virtualMachine1.getRecommendedSize())));
    }

    @Test
    public void testGetWorkloadsForPartialHostDetails() {
        Infrastructure hostMachineNew = new Infrastructure();
        Infrastructure virtualMachineNew = new Infrastructure();

        hostMachineNew.setName("Host");
        hostMachineNew.setId(9L);
        hostMachineNew.setMachineType("Physical");
        hostMachineNew.setDataCentre(centre);

        virtualMachineNew.setName("virtual");
        virtualMachineNew.setId(10L);
        virtualMachineNew.setMachineType("Virtual");
        virtualMachineNew.setHost(hostMachineNew);

        serverList.addAll(Arrays.asList(hostMachineNew,virtualMachineNew));
        List<Workload> workloads = new ArrayList<>();
        serverList.stream().forEach(infrastructure -> {
            workloads.add(carbonCalculatorService.fetchWorkloadDetails(infrastructure, 1L));
        });

        List<Workload> properWorkloads = workloads.stream().filter(Objects::nonNull).collect(Collectors.toList());
        assertEquals(properWorkloads.size(), 0);
    }
}
