package com.version1.pat.customer.config;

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
@SpringBootTest(classes = CustomerConfigController.class)
@EnableWebMvc
class CustomerConfigControllerTest {

    @Autowired
    WebApplicationContext webApplicationContext;

    private MockMvc mvc;

    @MockBean
    private CustomerConfigService CustomerConfigService;

    private CustomerConfig mockDc1 = new CustomerConfig();
    private CustomerConfig mockDc2 = new CustomerConfig();
    private List<CustomerConfig> mockDcList1 = new ArrayList<>();
    private List<CustomerConfig> mockDcList2 = new ArrayList<>();

    @BeforeEach
    public void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
        mockDc1.setId(1L);
        mockDc1.setType("machine_type");
        mockDc1.setCode("physical");

        mockDc2.setId(2L);
        mockDc2.setType("yes_no");
        mockDc2.setCode("yes");

        mockDcList1.add(mockDc1);
        mockDcList2.add(mockDc1);
        mockDcList2.add(mockDc2);
    }

    @Test
    public void testGetCustomerConfigsForCustomer() throws Exception {

        when(CustomerConfigService.getCustomerConfigsForCustomer(1L)).thenReturn(mockDcList1);

        MvcResult mvcResult = mvc.perform(
                get("/api/customers/{customerId}/configs", "1"))
                    .andExpect(status().isOk())
                    .andExpect(content().contentType(APPLICATION_XML_UTF8))
                    .andReturn();

        verify(CustomerConfigService, times(1)).getCustomerConfigsForCustomer(eq(1L));

        NodeList customer = ControllerUtil.xmlParser(mvcResult.getResponse().getContentAsString()).getElementsByTagName("item");

        for (int count = 0; count < customer.getLength(); count++) {
            Node node = customer.item(count);
            if (node.getNodeType() == Node.ELEMENT_NODE) {
                Element element = (Element) node;

                assertEquals(mockDcList1.get(count).getId().toString(),
                        element.getElementsByTagName("id").item(0).getTextContent());
                assertEquals(mockDcList1.get(count).getType(),
                        element.getElementsByTagName("type").item(0).getTextContent());
                assertEquals(mockDcList1.get(count).getCode(),
                        element.getElementsByTagName("code").item(0).getTextContent());
            }
        }

        assertEquals(1, customer.getLength());
    }

    @Test
    public void testGetDefaultCustomerConfigs() throws Exception {

        when(CustomerConfigService.getDefaultCustomerConfigs()).thenReturn(mockDcList2);

        MvcResult mvcResult = mvc.perform(
                get("/api/customers/default/configs"))
                    .andExpect(status().isOk())
                    .andExpect(content().contentType(APPLICATION_XML_UTF8))
                    .andReturn();

        verify(CustomerConfigService, times(1)).getDefaultCustomerConfigs();

        NodeList customer = ControllerUtil.xmlParser(mvcResult.getResponse().getContentAsString()).getElementsByTagName("item");

        for (int count = 0; count < customer.getLength(); count++) {
            Node node = customer.item(count);
            if (node.getNodeType() == Node.ELEMENT_NODE) {
                Element element = (Element) node;

                assertEquals(mockDcList2.get(count).getId().toString(),
                        element.getElementsByTagName("id").item(0).getTextContent());
                assertEquals(mockDcList2.get(count).getType(),
                        element.getElementsByTagName("type").item(0).getTextContent());
                assertEquals(mockDcList2.get(count).getCode(),
                        element.getElementsByTagName("code").item(0).getTextContent());
            }
        }

        assertEquals(2, customer.getLength());
    }

    @Test
    public void testSaveCustomerConfigs() throws Exception {
        List<CustomerConfig> mkCustomerConfigList = new ArrayList<>();
        Long customerId = 1L;
        CustomerConfig dc = new CustomerConfig();
        dc.setId(20L);
        dc.setType("type");
        dc.setCode("code");
        mkCustomerConfigList.add(dc);

        MvcResult mvcResult = mvc.perform(
                post("/api/customers/{customerId}/configs", 1)
                        .contentType(APPLICATION_JSON_UTF8)
                        .content(ControllerUtil.requestData(mkCustomerConfigList))
                        .accept(APPLICATION_JSON_UTF8))
                        .andExpect(status().isOk())
                        .andExpect(content().contentType(APPLICATION_JSON_UTF8))
                        .andReturn();

        verify(CustomerConfigService, times(1)).saveCustomerConfigs(anyList(), eq(customerId));
    }

    @Test
    public void testDeleteCustomerConfigs() throws Exception {
        List<Long> CustomerConfigIds = new ArrayList<>();
        CustomerConfigIds.add(1L);
        CustomerConfigIds.add(2L);

        MvcResult mvcResult = mvc.perform(
                delete("/api/customers/{customerId}/configs", 1)
                    .contentType(APPLICATION_JSON_UTF8)
                    .content(ControllerUtil.requestData(CustomerConfigIds))
                    .accept(APPLICATION_JSON_UTF8))
                    .andExpect(status().isOk())
                    .andReturn();

        verify(CustomerConfigService, times(1)).deleteCustomerConfigs(anyList(), eq(1L));

        assertEquals("{\"message\":\"Deleted CustomerConfigs details related to customerId 1\"}",
                mvcResult.getResponse().getContentAsString());
    }
}