package com.version1.pat.customer.portfolio.component;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static com.version1.pat.util.TestConstants.APPLICATION_JSON_UTF8;
import static com.version1.pat.util.TestConstants.APPLICATION_XML_UTF8;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.version1.pat.formatters.FieldFormattingService;
import com.version1.pat.customer.documents.Document;
import com.version1.pat.customer.documents.DocumentService;
import com.version1.pat.customer.documents.DocumentType;
import com.version1.pat.util.ControllerUtil;
import com.version1.pat.validation.ValidationService;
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
@SpringBootTest(classes = ComponentController.class)
@EnableWebMvc
class ComponentControllerTest {

    @Autowired
    WebApplicationContext webApplicationContext;

    private MockMvc mvc;

    @MockBean
    private ComponentService componentService;

    @MockBean
    private ValidationService validationService;

    @MockBean
    private DocumentService documentService;

    @MockBean
    private FieldFormattingService fieldFormattingService;

    private Component mockComp1 = new Component();
    private Component mockComp2 = new Component();
    private List<Component> mockComps1 = new ArrayList<>();
    private List<Component> mockComps2 = new ArrayList<>();


    @BeforeEach
    public void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
        mockComp1.setId(1L);
        mockComp1.setComponentName("Comp One");

        mockComp2.setId(2L);
        mockComp2.setComponentName("Comp One");

        mockComps1.add(mockComp1);
        mockComps2.add(mockComp1);
        mockComps2.add(mockComp2);

    }

    @Test
    public void testGetComponentsForCustomer() throws Exception {

        when(componentService.getComponentsForCustomer(1L)).thenReturn(mockComps1);

        MvcResult mvcResult = mvc.perform(get("/api/customers/{customerId}/components", "1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(APPLICATION_XML_UTF8))
                .andReturn();

        verify(componentService, times(1)).getComponentsForCustomer(eq(1L));

        NodeList components = ControllerUtil.xmlParser(mvcResult.getResponse().getContentAsString()).getElementsByTagName("item");

        for (int count = 0; count < components.getLength(); count++) {
            Node node = components.item(count);
            if (node.getNodeType() == Node.ELEMENT_NODE) {
                Element element = (Element) node;

                assertEquals(mockComps1.get(count).getId().toString(),
                        element.getElementsByTagName("id").item(0).getTextContent());
                assertEquals(mockComps1.get(count).getComponentName(),
                        element.getElementsByTagName("componentName").item(0).getTextContent());
            }
        }

        assertEquals(1, components.getLength());
    }

    @Test
    public void testGetComponentsForInfrastructure() throws Exception {
        when(componentService.getComponentsForInfrastructure(1L, 1L)).thenReturn(mockComps1);

        MvcResult mvcResult = mvc.perform(get("/api/customers/{customerId}/components/linked-to-infrastructure", "1")
                        .param("infrastructureId", "1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(APPLICATION_XML_UTF8))
                .andReturn();

        verify(componentService, times(1)).getComponentsForInfrastructure(eq(1L), eq(1L));

        NodeList components = ControllerUtil.xmlParser(mvcResult.getResponse().getContentAsString()).getElementsByTagName("item");

        for (int count = 0; count < components.getLength(); count++) {
            Node node = components.item(count);
            if (node.getNodeType() == Node.ELEMENT_NODE) {
                Element element = (Element) node;

                assertEquals(mockComps1.get(count).getId().toString(),
                        element.getElementsByTagName("id").item(0).getTextContent());
                assertEquals(mockComps1.get(count).getComponentName(),
                        element.getElementsByTagName("componentName").item(0).getTextContent());
            }
        }

        assertEquals(1, components.getLength());
    }

    @Test
    public void testGetComponentsForApplication() throws Exception {
        when(componentService.getComponentsForApplication(1L, 1L)).thenReturn(mockComps1);

        MvcResult mvcResult = mvc.perform(get("/api/customers/{customerId}/components/linked-to-application", "1")
                        .param("applicationId", "1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(APPLICATION_XML_UTF8))
                .andReturn();

        verify(componentService, times(1)).getComponentsForApplication(eq(1L), eq(1L));

        NodeList components = ControllerUtil.xmlParser(mvcResult.getResponse().getContentAsString()).getElementsByTagName("item");

        for (int count = 0; count < components.getLength(); count++) {
            Node node = components.item(count);
            if (node.getNodeType() == Node.ELEMENT_NODE) {
                Element element = (Element) node;

                assertEquals(mockComps1.get(count).getId().toString(),
                        element.getElementsByTagName("id").item(0).getTextContent());
                assertEquals(mockComps1.get(count).getComponentName(),
                        element.getElementsByTagName("componentName").item(0).getTextContent());
            }
        }

        assertEquals(1, components.getLength());
    }

    @Test
    public void testGetComponentById() throws Exception {
        when(componentService.getComponentById(1L, 1L)).thenReturn(mockComp1);

        MvcResult mvcResult = mvc.perform(
                        get("/api/customers/{customerId}/components/{componentId}", "1", "1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(APPLICATION_XML_UTF8))
                .andReturn();

        verify(componentService, times(1)).getComponentById(1L, 1L);

        NodeList components = ControllerUtil.xmlParser(mvcResult.getResponse().getContentAsString()).getElementsByTagName("Component");

        for (int count = 0; count < components.getLength(); count++) {
            Node node = components.item(count);
            if (node.getNodeType() == Node.ELEMENT_NODE) {
                Element element = (Element) node;

                assertEquals(mockComp1.getId().toString(),
                        element.getElementsByTagName("id").item(0).getTextContent());
                assertEquals(mockComp1.getComponentName(),
                        element.getElementsByTagName("componentName").item(0).getTextContent());
            }
        }

        assertEquals(1, components.getLength());
    }

    @Test
    public void testGetUnlinkedComponentsForInfrastructure() throws Exception {
        when(componentService.getUnlinkedComponentsForInfrastructure(1L, 1L)).thenReturn(mockComps1);

        MvcResult mvcResult = mvc.perform(
                        get("/api/customers/{customerId}/components/unlinked-to-infrastructure", "1", "1")
                                .param("infrastructureId", "1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(APPLICATION_XML_UTF8))
                .andReturn();

        verify(componentService, times(1)).getUnlinkedComponentsForInfrastructure(eq(1L), eq(1L));

        NodeList components = ControllerUtil.xmlParser(mvcResult.getResponse().getContentAsString()).getElementsByTagName("item");

        for (int count = 0; count < components.getLength(); count++) {
            Node node = components.item(count);
            if (node.getNodeType() == Node.ELEMENT_NODE) {
                Element element = (Element) node;

                assertEquals(mockComps1.get(count).getId().toString(),
                        element.getElementsByTagName("id").item(0).getTextContent());
                assertEquals(mockComps1.get(count).getComponentName(),
                        element.getElementsByTagName("componentName").item(0).getTextContent());
            }
        }

        assertEquals(1, components.getLength());
    }

    @Test
    public void testGetUnlinkedComponentsForApplication() throws Exception {
        when(componentService.getUnlinkedComponentsForApplication(1L, 2L)).thenReturn(mockComps2);

        MvcResult mvcResult = mvc.perform(
                        get("/api/customers/{customerId}/components/unlinked-to-application", "1")
                                .param("applicationId", "2"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(APPLICATION_XML_UTF8))
                .andReturn();

        verify(componentService, times(1)).getUnlinkedComponentsForApplication(eq(1L), eq(2L));

        NodeList components = ControllerUtil.xmlParser(mvcResult.getResponse().getContentAsString())
                .getElementsByTagName("item");

        for (int count = 0; count < components.getLength(); count++) {
            Node node = components.item(count);
            if (node.getNodeType() == Node.ELEMENT_NODE) {
                Element element = (Element) node;

                assertEquals(mockComps2.get(count).getId().toString(),
                        element.getElementsByTagName("id").item(0).getTextContent());
                assertEquals(mockComps2.get(count).getComponentName(),
                        element.getElementsByTagName("componentName").item(0).getTextContent());
            }
        }

        assertEquals(2, components.getLength());
    }

    @Test
    public void testSaveComponents() throws Exception {
        List<ComponentDto> componentDtoList = new ArrayList<>();
        ComponentDto componentDto = new ComponentDto();
        componentDto.setId(1L);
        componentDto.setComponentName("Test Comp");
        componentDtoList.add(componentDto);

        Document doc = new Document();
        doc.setId(1L);
        doc.setDocumentType(DocumentType.AZURE_MIGRATE.getType());
        componentDto.setDocument(doc);

        when(documentService.findById(any())).thenReturn(Optional.of(doc));

        mvc.perform(post("/api/customers/{customerId}/components","1")
                        .contentType(APPLICATION_JSON_UTF8)
                        .content(ControllerUtil.requestData(componentDtoList))
                        .accept(APPLICATION_JSON_UTF8))
                .andExpect(status().isNoContent());

        verify(componentService, times(1))
                .saveList(any(List.class));
    }

    @Test
    public void testSaveComponent() throws Exception {
        ComponentDto componentDto = new ComponentDto();
        componentDto.setId(1L);
        componentDto.setComponentName("Test Comp");
        componentDto.setCustomerId(1L);

        mvc.perform(
                        patch("/api/customers/{customerId}/components/{entityId}","1", "1")
                                .contentType(APPLICATION_JSON_UTF8)
                                .content(ControllerUtil.requestData(componentDto))
                                .accept(APPLICATION_JSON_UTF8))
                .andExpect(status().isNoContent());

        verify(componentService, times(1))
                .saveSingle(any(ComponentDto.class));
    }

    @Test
    public void testDeleteComponent() throws Exception {
        mvc.perform(
                        delete("/api/customers/{customerId}/components/{componentId}",
                                "1", "1" )
                                .contentType(APPLICATION_JSON_UTF8)
                                .accept(APPLICATION_JSON_UTF8))
                .andExpect(status().isOk());

        verify(componentService, times(1))
                .deleteComponent(eq(1L),eq(1L));

    }

    @Test
    public void testGetUnlinkedApplicationsForMigration() throws Exception {
        when(componentService.getUnlinkedComponentsForMigration(1L))
            .thenReturn(mockComps1);

        MvcResult mvcResult = mvc.perform(
                get("/api/customers/{customerId}/components/unlinked-to-migration", "1"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(APPLICATION_XML_UTF8))
            .andReturn();

        verify(componentService, times(1))
            .getUnlinkedComponentsForMigration(eq(1L));

        NodeList comp = ControllerUtil.xmlParser(mvcResult.getResponse().getContentAsString())
            .getElementsByTagName("item");

        for (int count = 0; count < comp.getLength(); count++) {
            Node node = comp.item(count);
            if (node.getNodeType() == Node.ELEMENT_NODE) {
                Element element = (Element) node;

                assertEquals(mockComps1.get(count).getId().toString(),
                    element.getElementsByTagName("id").item(0).getTextContent());
                assertEquals(mockComps1.get(count).getComponentName(),
                    element.getElementsByTagName("componentName").item(0).getTextContent());
            }
        }

        assertEquals(1, comp.getLength());
    }

}