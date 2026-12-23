package com.version1.pat.customer;

import com.version1.pat.boot.config.ModelMapperConfig;
import com.version1.pat.customer.migration.wave.migrationrecord.MigrationStatus;
import com.version1.pat.util.AuthUtilsTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;

import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith(MockitoExtension.class)
public class CustomerDtoMapperIntegrationTest {

    @Test
    public void test_mapDto() {

        AuthUtilsTest.setupMock();
        ModelMapper modelMapper = new ModelMapperConfig().modelMapper();
        CustomerDtoMapper customerDtoMapper = new CustomerDtoMapper(modelMapper);

        Customer customer = CustomerTest.getMockCustomerFullyPopulated();
        CustomerDto dto = customerDtoMapper.toDto(customer);
        assertEquals("Test Customer", dto.getCustomerName());
        assertEquals(2, dto.getApplications().getRecords().size());
        assertEquals(1, dto.getApplications().getRecords().stream().filter(app -> app.getId().equals(1l)).findFirst().get().getLinkedInfrastructureIds().size());
        assertEquals(2, dto.getApplications().getRecords().stream().filter(app -> app.getId().equals(1l)).findFirst().get().getLinkedComponentIds().size());
        assertEquals(1, dto.getComponents().getRecords().stream().filter(comp -> comp.getId().equals(1l)).findFirst().get().getLinkedApplicationIds().size());
        assertEquals(1, dto.getComponents().getRecords().stream().filter(comp -> comp.getId().equals(1l)).findFirst().get().getLinkedInfrastructureIds().size());
        assertEquals(2, dto.getInfrastructures().getRecords().stream().filter(infra -> infra.getId().equals(1l)).findFirst().get().getLinkedApplicationIds().size());
        assertEquals(0, dto.getInfrastructures().getRecords().stream().filter(infra -> infra.getId().equals(1l)).findFirst().get().getLinkedComponentIds().size());
        assertEquals(true, dto.getBusinessCapabilities().stream().filter(capabilityDto -> capabilityDto.getId().equals(1l)).findFirst().get().getName().equals("External"));
        assertEquals(1, dto.getApplications().getRecords().stream().filter(app -> app.getId().equals(1l)).findFirst().get().getLinkedSubCapabilityIds().size());
        assertEquals(1, dto.getBusinessCapabilities().stream().filter(capabilityDto -> capabilityDto.getId().equals(1l)).findFirst().get().getLinkedSubCapabilities().size());
        assertEquals("Wave1", dto.getInfrastructures().getRecords().stream().filter(infra -> infra.getId().equals(1L) && infra.getMigrationStatus().equals(MigrationStatus.NOT_STARTED)).findAny().get().getWaveName());
        assertEquals(MigrationStatus.NOT_STARTED, dto.getInfrastructures().getRecords().stream().filter(infra -> infra.getId().equals(1L) && infra.getWaveName().equals("Wave1")).findAny().get().getMigrationStatus());
        assertEquals(dto.getIsUserCustomerAdmin(), Boolean.TRUE);
    }
}
