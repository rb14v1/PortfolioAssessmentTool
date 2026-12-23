package com.version1.pat.customer.config;

import com.version1.pat.customer.Customer;
import com.version1.pat.customer.CustomerRepository;
import com.version1.pat.boot.exception.ApiException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomerConfigServiceTest {

    @Mock
    private CustomerConfigRepository CustomerConfigRepository;

    @Mock
    private CustomerRepository customerRepository;

    @InjectMocks
    private CustomerConfigService CustomerConfigService;


    @Test
    public void testFindByMinMax() {

        String type = "data_classification_rating";
        int value = 1;
        String expected = type;

        when(CustomerConfigRepository.findByMinMax(type, value)).thenReturn(expected);

        String actual = CustomerConfigService.findByMinMax(type, value);

        verify(CustomerConfigRepository, times(1)).findByMinMax(type, value);

        assertEquals(expected, actual);
    }

    @Test
    public void testCopyDefaultCustomerConfig() {
        Long customerId = 1L;
        CustomerConfigService.copyDefaultCustomerConfig(customerId);

        verify(CustomerConfigRepository, times(1)).copyDefaultCustomerConfig(customerId);
    }

    @Test
    public void testGetCustomerConfigsForCustomer() {
        Long customerId = 1L;
        List<CustomerConfig> expected  = new ArrayList<>();
        CustomerConfig customerConfig = new CustomerConfig();
        Customer customer = new Customer();
        customer.setId(1L);
        customerConfig.setCustomer(customer);
        expected.add(customerConfig);

        when(CustomerConfigRepository.getCustomerConfigs(customerId)).thenReturn(expected);

        List<CustomerConfig> actual = CustomerConfigService.getCustomerConfigsForCustomer(customerId);

        verify(CustomerConfigRepository, times(1)).getCustomerConfigs(customerId);

        assertEquals(expected, actual);
    }

    @Test
    public void testGetDefaultCustomerConfigs() {
        List<CustomerConfig> expected  = new ArrayList<>();
        CustomerConfig customerConfig = new CustomerConfig();
        Customer customer = new Customer();
        customer.setId(10L);
        customerConfig.setCustomer(customer);
        expected.add(customerConfig);

        when(CustomerConfigRepository.getDefaultCustomerConfigs()).thenReturn(expected);

        List<CustomerConfig> actual = CustomerConfigService.getDefaultCustomerConfigs();

        verify(CustomerConfigRepository, times(1)).getDefaultCustomerConfigs();

        assertEquals(expected, actual);
    }

    @Test
    public void testApiExceptionSaveCustomerConfigs() {
        Long customerId = 15L;
        List<CustomerConfig> customerConfigs = new ArrayList<>();
        CustomerConfig customerConfig = new CustomerConfig();
        Customer customer = new Customer();
        customer.setId(15L);
        customerConfig.setCustomer(customer);
        customerConfigs.add(customerConfig);

        Exception exception = assertThrows(ApiException.class, () -> CustomerConfigService.saveCustomerConfigs(customerConfigs, customerId));
        assertEquals("No value present", exception.getMessage());
    }

    @Test
    public void testApiExceptionDeleteCustomerConfigs() throws ApiException {
        Long customerId = 15L;
        List<Long> configIds = new ArrayList<>();
        configIds.add(10L);

        Exception exception = assertThrows(ApiException.class, () -> CustomerConfigService.deleteCustomerConfigs(configIds, customerId));
        assertEquals("Invalid config details passed, Id 10 not found for customer 15", exception.getMessage());
    }
}