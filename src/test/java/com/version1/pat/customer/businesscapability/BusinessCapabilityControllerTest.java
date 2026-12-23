package com.version1.pat.customer.businesscapability;

import com.version1.pat.customer.Customer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(SpringExtension.class)
@SpringBootTest(classes = BusinessCapabilityController.class)
@EnableWebMvc
public class BusinessCapabilityControllerTest {

    @Autowired
    WebApplicationContext webApplicationContext;

    private MockMvc mvc;

    @MockBean
    private BusinessCapabilityService businessCapabilityService;

    private Customer mockCustomer = new Customer();

    private BusinessCapability businessCapability = new BusinessCapability();

    @BeforeEach
    public void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
        mockCustomer.setId(1L);
        mockCustomer.setCustomerName("Customer");
        businessCapability.setCustomer(mockCustomer);
        businessCapability.setName("Business Capability");
        businessCapability.setId(1L);
    }

    @Test
    public void testUploadBusinessCapabilitiesDocument() throws Exception {
        MockMultipartFile mockMultipartFile = new MockMultipartFile("file", "TestDocument.txt",
                "text/plain", "<Document></Document>".getBytes());

        mvc.perform(
                        multipart("/api/customers/{customerId}/businesscapabilities/{capabilityId}/upload","1","1")
                                .file(mockMultipartFile)
                                .param("fileType", "xml"))
                .andExpect(status().isCreated())
                .andExpect(content().string("Business capability offline template document upload is successful"));

        verify(businessCapabilityService, times(1))
                .uploadBusinessCapabilityDocument(any(MultipartFile.class), eq(1L), eq(1L));
    }

}
