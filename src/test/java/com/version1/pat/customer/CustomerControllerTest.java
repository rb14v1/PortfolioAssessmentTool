package com.version1.pat.customer;

import com.version1.pat.features.PATFeatureService;
import com.version1.pat.notifications.NotificationsService;
import com.version1.pat.util.AuthUtilsTest;
import com.version1.pat.util.ControllerUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import java.util.ArrayList;
import java.util.List;

import static com.version1.pat.util.TestConstants.APPLICATION_JSON_UTF8;
import static com.version1.pat.util.TestConstants.APPLICATION_XML_UTF8;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(SpringExtension.class)
@SpringBootTest(classes = CustomerController.class)
@EnableWebMvc
public class CustomerControllerTest {

    @Autowired
    WebApplicationContext webApplicationContext;


    private MockMvc mvc;

    @MockBean
    private CustomerService customerService;

    @MockBean
    private NotificationsService notificationsService;

    @MockBean
    private PATFeatureService patFeatureService;

    private Customer mockCustomer1 = new Customer();
    private Customer mockCustomer2 = new Customer();
    private List<Customer> mockCustomers = new ArrayList<>();

    @BeforeEach
    public void setUp() {
        AuthUtilsTest.setupMock();
        mvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
        AuditInfo auditInfoExp = new AuditInfo();
        auditInfoExp.setCreatedBy("Daniel Lilburn");

        mockCustomer1.setId(1L);
        mockCustomer1.setCustomerName("Version 1");
        mockCustomer1.setComment("Test Customer 1");
        mockCustomer1.setStatus("PENDING");
        mockCustomer1.setAuditInfo(auditInfoExp);

        mockCustomer2.setId(2L);
        mockCustomer2.setCustomerName("Version 2");
        mockCustomer2.setComment("Test Customer 2");
        mockCustomer2.setStatus("PENDING");
        mockCustomer2.setAuditInfo(auditInfoExp);

        mockCustomers.add(mockCustomer1);
        mockCustomers.add(mockCustomer2);
    }

    @Test
    public void testGetAllCustomers() throws Exception {

        MvcResult mvcResult = mvc.perform(
                        get("/api/customers"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(APPLICATION_XML_UTF8))
                .andReturn();

        verify(customerService, times(1)).getAllCustomers();

        NodeList customer = ControllerUtil.xmlParser(mvcResult.getResponse().getContentAsString()).getElementsByTagName("item");

        for (int count = 0; count < customer.getLength(); count++) {
            Node node = customer.item(count);
            if (node.getNodeType() == Node.ELEMENT_NODE) {
                Element element = (Element) node;

                assertEquals(mockCustomers.get(count).getId().toString(),
                    element.getElementsByTagName("id").item(0).getTextContent());
                assertEquals(mockCustomers.get(count).getCustomerName(),
                    element.getElementsByTagName("customerName").item(0).getTextContent());
                assertEquals(mockCustomers.get(count).getComment(),
                    element.getElementsByTagName("comment").item(0).getTextContent());
                assertEquals(mockCustomers.get(count).getStatus(),
                    element.getElementsByTagName("status").item(0).getTextContent());
            }
        }
    }

    @Test
    public void testAddCustomer() throws Exception {
        CustomerDto mockCustomerDto = new CustomerDto();
        mockCustomerDto.setCustomerName("Version 1");

        when(customerService.addCustomer(any())).thenReturn(mockCustomer1);

        mvc.perform(
                post("/api/customers")
                    .contentType(APPLICATION_JSON_UTF8)
                    .content(ControllerUtil.requestData(mockCustomerDto))
                    .accept(APPLICATION_JSON_UTF8))
            .andExpect(status().isCreated())
            .andExpect(content().json("{\"id\":1,\"customerName\":\"Version 1\"," +
                "\"status\":\"PENDING\", \"comment\":\"Test Customer 1\", " +
                "\"auditInfo\":{\"createdBy\":\"Daniel Lilburn\"," +
                "\"modifiedBy\":null,\"createdDate\":null,\"lastModifiedDate\":null}}"));

        verify(customerService, times(1)).addCustomer(any(CustomerDto.class));

    }

    @Test
    public void testUpdateCustomer() throws Exception {
        CustomerDto mockCustomerDto = new CustomerDto();
        mockCustomerDto.setCustomerName("Version 1");

        mvc.perform(
                        patch("/api/customers/{customerId}", "1")
                                .contentType(APPLICATION_JSON_UTF8)
                                .content(ControllerUtil.requestData(mockCustomerDto))
                                .accept(APPLICATION_JSON_UTF8))
                .andExpect(status().isNoContent());

        verify(customerService, times(1)).updateCustomer(any(CustomerDto.class),  eq(1L));
    }

    @Test
    public void testDeleteCustomer() throws Exception {
        mvc.perform(
                        delete("/api/customers/{customerId}", "1")
                                .contentType(APPLICATION_XML_UTF8)
                                .accept(APPLICATION_XML_UTF8))
                .andExpect(status().isNoContent());

        verify(customerService, times(1)).deleteCustomer(1L);
    }
}
