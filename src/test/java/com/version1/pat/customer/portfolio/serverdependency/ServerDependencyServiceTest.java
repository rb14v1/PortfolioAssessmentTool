package com.version1.pat.customer.portfolio.serverdependency;


import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.version1.pat.customer.AuditInfo;
import com.version1.pat.customer.Customer;

import com.version1.pat.customer.portfolio.infrastructure.Infrastructure;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class ServerDependencyServiceTest {

  @Mock
  private ServerDependencyRepository serverDependencyRepository;
  @Mock
  private ServerDependencyDto serverDependencyDto;
  @InjectMocks
  private ServerDependencyService serverDependencyService;

  private List<ServerDependency> mockServerDependencies = new ArrayList<>();
  private Infrastructure mockInfra = new Infrastructure();
  private Infrastructure mockInfra1 = new Infrastructure();
  private ServerDependency mockServerDependency = new ServerDependency();
  private ServerDependencyDto mockServerDependencyDto = new ServerDependencyDto();
  private Customer mockCustomer = new Customer();

  @BeforeEach
  public void setUp() {
    AuditInfo auditInfo = new AuditInfo();
    auditInfo.setCreatedBy("Dylan Sheridan");

    mockInfra.setId(1L);
    mockInfra.setName("Infra Name");
    mockInfra.setAuditInfo(auditInfo);
    mockInfra.setVmHost("VmHost");
    mockInfra.setInScope(true);

    mockInfra1.setId(2L);
    mockInfra1.setName("Infra Name");
    mockInfra1.setAuditInfo(auditInfo);
    mockInfra1.setVmHost("VmHost");
    mockInfra1.setInScope(true);

    mockCustomer.setId(1L);
    mockCustomer.setCustomerName("Test");

    mockServerDependency.setId(1L);
    mockServerDependency.setCustomer(mockCustomer);
    mockServerDependency.setSource(mockInfra);
    mockServerDependency.setSourceApp("Azure");
    mockServerDependency.setSourceIp("10.10.10.10");
    mockServerDependency.setDestination(mockInfra1);
    mockServerDependency.setDestinationApp("Aws");
    mockServerDependency.setDestinationIp("101.10.10.101");
    mockServerDependencies.add(mockServerDependency);

    mockServerDependencyDto.setFrequency(1L);
  }

  @Test
  public void testGetServerDependenciesForCustomer() {
    Long customerId = 1L;
    Long expected = 1L;

    when(serverDependencyRepository.getServerDependenciesForCustomer(customerId)).thenReturn(mockServerDependencies);

    List<ServerDependencyDto> actual = serverDependencyService.getServerDependenciesForCustomer(customerId);

    verify(serverDependencyRepository, times(1)).getServerDependenciesForCustomer(eq(customerId));
    assertEquals(expected, actual.get(0).getId());
    assertEquals("Azure", actual.get(0).getSourceApp());
    assertEquals("1", actual.get(0).getSourceId());
    assertEquals("10.10.10.10", actual.get(0).getSourceIp());
    assertEquals("2", actual.get(0).getDestinationId());
    assertEquals("Aws", actual.get(0).getDestinationApp());
    assertEquals("101.10.10.101", actual.get(0).getDestinationIp());
    assertEquals(1L, actual.get(0).getFrequency());

  }

}
