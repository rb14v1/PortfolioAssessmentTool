package com.version1.pat.carboncalculator.carbonfootprint;

import java.util.ArrayList;
import java.util.List;

import static com.version1.pat.util.TestConstants.APPLICATION_XML_UTF8;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.version1.pat.customer.portfolio.infrastructure.Infrastructure;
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

@ExtendWith(SpringExtension.class)
@SpringBootTest(classes = CarbonFootprintController.class)
@EnableWebMvc
class CarbonFootprintControllerTest {

    @Autowired
    WebApplicationContext webApplicationContext;

    private MockMvc mvc;

    @MockBean
    private CarbonFootprintService carbonFootprintService;

    private CarbonFootprint carbonFootprint = new CarbonFootprint();
    private List<CarbonFootprint> mockCarbonFootprints = new ArrayList<>();

    @BeforeEach
    public void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();

        Infrastructure infra = new Infrastructure();
        infra.setId(1L);
        infra.setName("Infra One");

        carbonFootprint.setId(1L);
        carbonFootprint.setClientId("TestID");
        carbonFootprint.setYear(1);
        carbonFootprint.setInfrastructure(infra);

        mockCarbonFootprints.add(carbonFootprint);
    }

//    @Test
//    public void testGetCarbonFootprintForCustomer() throws Exception {
//        when(carbonFootprintService.getCarbonFootprintForCustomer(1L)).thenReturn(mockCarbonFootprints.toString());
//
//        MvcResult mvcResult = mvc.perform(get("/api/carbonfootprint/{customerId}", "1"))
//            .andExpect(status().isOk())
//            .andExpect(content().contentType(APPLICATION_XML_UTF8))
//            .andReturn();
//
//        verify(carbonFootprintService, times(1)).getCarbonFootprintForCustomer(eq(1L));
//
//        NodeList carbonEmission =
//            ControllerUtil.xmlParser(mvcResult.getResponse().getContentAsString()).getElementsByTagName(
//                "item");
//
//        for (int count = 0; count < carbonEmission.getLength(); count++) {
//            Node node = carbonEmission.item(count);
//            if (node.getNodeType() == Node.ELEMENT_NODE) {
//                Element element = (Element) node;
//
//                assertEquals(mockCarbonFootprints.get(count).getId().toString(),
//                    element.getElementsByTagName("id").item(0).getTextContent());
//                assertEquals(mockCarbonFootprints.get(count).getClientId(),
//                    element.getElementsByTagName("clientId").item(0).getTextContent());
//            }
//        }
//
//        assertEquals(1, carbonEmission.getLength());
//    }

    @Test
    public void testRefreshEmptyInfraCarbonData() throws Exception {
        when(carbonFootprintService.refreshEmptyInfraCarbonData(1L)).thenReturn(mockCarbonFootprints);

        MvcResult mvcResult = mvc.perform(get("/api/carbonfootprint/{customerId}/refresh", "1"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(APPLICATION_XML_UTF8))
            .andReturn();

        verify(carbonFootprintService, times(1)).refreshEmptyInfraCarbonData(eq(1L));

        NodeList carbonEmission =
            ControllerUtil.xmlParser(mvcResult.getResponse().getContentAsString()).getElementsByTagName(
                "item");

        for (int count = 0; count < carbonEmission.getLength(); count++) {
            Node node = carbonEmission.item(count);
            if (node.getNodeType() == Node.ELEMENT_NODE) {
                Element element = (Element) node;

                assertEquals(mockCarbonFootprints.get(count).getId().toString(),
                    element.getElementsByTagName("id").item(0).getTextContent());
                assertEquals(Integer.toString(mockCarbonFootprints.get(count).getYear()),
                    element.getElementsByTagName("year").item(0).getTextContent());
            }
        }

        assertEquals(1, carbonEmission.getLength());
    }

    @Test
    public void testFindByInfrastructure() throws Exception {
        when(carbonFootprintService.findByInfrastructureId(1L, "1")).thenReturn(mockCarbonFootprints);

        MvcResult mvcResult = mvc.perform(get("/api/carbonfootprint/{customerId}/infrastructure", "1")
                .param("infrastructureId", "1"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(APPLICATION_XML_UTF8))
            .andReturn();

        verify(carbonFootprintService, times(1)).findByInfrastructureId(eq(1L), eq("1"));

        NodeList carbonEmission =
            ControllerUtil.xmlParser(mvcResult.getResponse().getContentAsString()).getElementsByTagName(
                "item");

        for (int count = 0; count < carbonEmission.getLength(); count++) {
            Node node = carbonEmission.item(count);
            if (node.getNodeType() == Node.ELEMENT_NODE) {
                Element element = (Element) node;

                assertEquals(mockCarbonFootprints.get(count).getId().toString(),
                    element.getElementsByTagName("id").item(0).getTextContent());
                assertEquals(mockCarbonFootprints.get(count).getClientId(),
                    element.getElementsByTagName("clientId").item(0).getTextContent());
            }
        }

        assertEquals(1, carbonEmission.getLength());
    }

    @Test
    public void testFindByInfrastructureAndYear() throws Exception {
        when(carbonFootprintService.findByInfrastructureIdAndYear(1L, 1, "1")).thenReturn(carbonFootprint);

        MvcResult mvcResult = mvc.perform(get("/api/carbonfootprint/{customerId}/infrastructure_year", "1")
                .param("infrastructureId", "1")
                .param("year", "1"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(APPLICATION_XML_UTF8))
            .andReturn();

        verify(carbonFootprintService, times(1)).findByInfrastructureIdAndYear(eq(1L), eq(1), eq("1"));

        NodeList carbonEmission =
            ControllerUtil.xmlParser(mvcResult.getResponse().getContentAsString()).getElementsByTagName(
                "CarbonFootprint");

        for (int count = 0; count < carbonEmission.getLength(); count++) {
            Node node = carbonEmission.item(count);
            if (node.getNodeType() == Node.ELEMENT_NODE) {
                Element element = (Element) node;

                assertEquals(mockCarbonFootprints.get(count).getId().toString(),
                    element.getElementsByTagName("id").item(0).getTextContent());
                assertEquals(mockCarbonFootprints.get(count).getClientId(),
                    element.getElementsByTagName("clientId").item(0).getTextContent());
            }
        }

        assertEquals(1, carbonEmission.getLength());
    }
}