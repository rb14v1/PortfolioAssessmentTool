package com.version1.pat.customer.portfolio.rules;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.version1.pat.customer.Customer;
import com.version1.pat.customer.CustomerRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class RulesServiceTest {

    @Mock
    private ApplicationRules applicationRules;

    @Mock
    private InfrastructureRules infrastructureRules;

    @Mock
    private ComponentRules componentRules;

    @Mock
    private DependencyRules dependencyRules;

    @Mock
    private CustomerRepository customerRepository;

    @InjectMocks
    private RulesService rulesService;

    @Test
    void test_applyRules() {
        Customer customer = new Customer();
        customer.setId(1L);
        customer.setDocuments(new HashSet<>());
        customer.setStatus("In-Progress");

        when(customerRepository.findById(customer.getId())).thenReturn(Optional.of(customer));

        rulesService.applyRules(1l, null);

        verify(infrastructureRules, times(1)).apply(customer, Optional.empty());
        verify(applicationRules, times(1)).apply(customer, Optional.empty());
        verify(componentRules, times(1)).apply(customer, Optional.empty());
        verify(dependencyRules, times(1)).apply(customer, Optional.empty());
    }

    @Test
    void test_getEffectiveHealthRAG() {
        assertEquals("Red",rulesService.getEffectiveHealthRAG(Arrays.asList("Red","Red", "Green")));
        assertEquals("Red",rulesService.getEffectiveHealthRAG(Arrays.asList("Red","Green", "Green", "Amber")));
        assertEquals("Red",rulesService.getEffectiveHealthRAG(Arrays.asList("Red","Green", "Green", "Amber", "Red")));
        assertEquals("Red",rulesService.getEffectiveHealthRAG(Arrays.asList("Amber","Red", "Green", "Amber")));
        assertEquals("Amber",rulesService.getEffectiveHealthRAG(Arrays.asList("Amber","Green", "Green")));
        assertEquals("Amber",rulesService.getEffectiveHealthRAG(Arrays.asList("Amber","None", "Green")));
        assertEquals("Red",rulesService.getEffectiveHealthRAG(Arrays.asList("Green","None", "Amber", "Red")));
        assertEquals("Green",rulesService.getEffectiveHealthRAG(Arrays.asList("None","None", "Green")));
        assertEquals("Amber",rulesService.getEffectiveHealthRAG(Arrays.asList("Green","Amber", "Green")));
        assertEquals("Green",rulesService.getEffectiveHealthRAG(Arrays.asList("None","None", "Green")));
        assertEquals("",rulesService.getEffectiveHealthRAG(Arrays.asList("None","None")));
    }

}